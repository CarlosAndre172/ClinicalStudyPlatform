# T232 · Testes da lista

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 4h · **Prazo:** Qua 10/02  
> **Depende de:** T230, T231  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir a lista de espera com testes: entrada sem consentimento, entrada com vaga livre, ordem, inclusão simultânea, candidato que perdeu a elegibilidade, permissões e componentes.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Testes de referência: `ParticipacaoServiceTest`, `ParticipacaoEndpointTest`, `ParticipacaoConcorrenciaTest`, `CandidatoServiceTest`, `DisparoSimultaneo`.
- Regras da T228, endpoints da T229, telas da T230, painel da T231.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ListaEsperaServiceTest.java` | Alterar | Regras |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ListaEsperaEndpointTest.java` | Alterar | Status e permissões |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ListaEsperaConcorrenciaTest.java` | Criar | Inclusões simultâneas |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ParticipacaoServiceTest.java` | Alterar | Inclusão direta com fila |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ParticipacaoConcorrenciaTest.java` | Alterar | Fila e vaga |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaListaEspera.test.tsx` | Alterar | Componente |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/candidato/SecaoInclusao.test.tsx` | Alterar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T232-NN`) precisam estar atendidos para a task ser concluída.

### Entrada
- **RQ-T232-01** Entrada **sem consentimento** (`CONSENTIMENTO_AUSENTE`), **não elegível** (`CANDIDATO_NAO_ELEGIVEL`), **com vaga livre** (`LISTA_ESPERA_SEM_LIMITE_ATINGIDO`), já incluído, já na lista (`CANDIDATO_JA_NA_LISTA`), estudo fora de recrutamento.

### Ordem e inclusão
- **RQ-T232-02** Ordem da fila por entrada; incluir o próximo respeita a ordem; inclusão direta de quem não é o primeiro → `FORA_DA_ORDEM_DA_FILA`; fila vazia; sem vaga para incluir.
- **RQ-T232-03** **Inclusão simultânea** (PostgreSQL): duas chamadas de `incluir-proximo` com uma só vaga → um 201 e um 409; uma inclusão direta do primeiro contra `incluir-proximo` → um só participante criado; nunca a vaga excedida (repetir 50 vezes).

### Condições perdidas (regra 12)
- **RQ-T232-04** Candidato que **perdeu a elegibilidade** (reavaliação reprovada) sai da fila na hora, o seguinte assume a vez e `incluir-proximo` devolve quem saiu da vez; estudo que sai de recrutamento encerra as entradas.

### Permissões e componentes
- **RQ-T232-05** Coordenador escreve; pesquisador só lê; participante e admin 403; coordenador de outro estudo 404.
- **RQ-T232-06** Componentes: botão por vaga, lista e Incluir próximo, 409 com mensagem da regra, ficha com posição.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções; operações 12 a 15.

## 6. Testes

`./mvnw verify` (H2 e PostgreSQL) e `npm test`; cobertura de `ListaEsperaService` e `RegraListaEspera`.

## 7. Critérios de aceite

- [ ] Entrada, ordem, inclusão simultânea e perda de elegibilidade estão cobertas.
- [ ] As permissões e os componentes estão testados.

## 8. Cuidados e fora de escopo

- Concorrência sem `@Transactional` no teste.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF29** (interface Web; requisitos relacionados: RF07, RF08, RF09, RF10, RF11): “Manter uma lista de espera de candidatos elegíveis e com consentimento registrado quando o estudo atingir o limite de vagas.”

### 9.2 Critério de aceite do PBI (planejamento)

> a entrada exige elegibilidade e consentimento; a lista é ordenada pela data de entrada; a inclusão é feita por usuário autorizado, na ordem; antes de incluir, o sistema verifica de novo as pré-condições do RF11; o candidato mantém o cadastro ao mudar de situação.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T232 · Testes da lista.** Escreva os testes junto com o código. Primeiro teste entrada sem consentimento, entrada com vaga livre, ordem, inclusão simultânea e candidato que perdeu a elegibilidade. Depois teste permissões. Por fim, escreva os testes de componente.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
