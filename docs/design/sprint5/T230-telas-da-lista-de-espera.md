# T230 · Telas da lista de espera

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 4h · **Prazo:** Sex 05/02  
> **Depende de:** T229  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Oferecer a ação Colocar na lista de espera quando as vagas estiverem esgotadas, criar a lista ordenada com posição e data de entrada e a ação Incluir próximo, mostrar a situação na ficha do candidato e tratar os erros 409 com a mensagem da regra.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `SecaoInclusao.tsx` (ficha do candidato) mostra "Incluir no estudo" e a mensagem de vagas esgotadas; `AbaCandidatos.tsx` lista candidatos por situação; `abas.ts` define as abas do estudo e a visibilidade por perfil.
- API: operações 12 a 15 (T229); só o coordenador escreve.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/candidato/SecaoInclusao.tsx` | Alterar | Colocar na lista de espera quando não há vaga |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/candidato/FichaCandidatoPage.tsx` | Alterar | Situação "Em espera" e posição |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaListaEspera.tsx` | Criar | Lista ordenada e Incluir próximo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas.ts` | Alterar | Nova aba no recrutamento |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaCandidatos.tsx` | Alterar | Situação `EM_ESPERA` |
| `web/ClinicalStudyPB/src/api/listaEspera.ts` | Criar | Chamadas e tipos |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/mensagensInclusao.ts` | Alterar | Mensagens por código |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaListaEspera.test.tsx` | Criar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T230-NN`) precisam estar atendidos para a task ser concluída.

### Entrar na lista
- **RQ-T230-01** Na ficha do candidato elegível e consentido, quando as vagas estiverem **esgotadas**, o botão "Incluir no estudo" é substituído por **Colocar na lista de espera** (só coordenador); com vaga livre, o fluxo normal permanece.
- **RQ-T230-02** Candidato `EM_ESPERA`: a ficha mostra o selo **Em espera**, a posição ("3º da fila"), a data de entrada e a ação **Remover da lista** (coordenador).

### Lista ordenada
- **RQ-T230-03** A aba **Lista de espera** (visível no recrutamento e na execução) mostra a fila: posição, código, nome, data/hora de entrada e quem colocou; ação **Incluir próximo** (só coordenador, habilitada quando há vaga e fila) com o nome do primeiro no texto de confirmação.
- **RQ-T230-04** Depois de incluir, mostrar o resultado, inclusive **quem saiu da vez** (`removidosDaVez`) com o motivo ("Maria Souza saiu da vez: avaliação de elegibilidade reprovada").
- **RQ-T230-05** Pesquisador vê a lista sem ações; fila vazia mostra "Ninguém na lista de espera".

### Erros 409
- **RQ-T230-06** Cada 409 mostra a mensagem da regra, sem texto genérico: `LISTA_ESPERA_SEM_LIMITE_ATINGIDO` ("Há vaga: inclua o candidato diretamente"), `FORA_DA_ORDEM_DA_FILA` ("O próximo da fila é {nome}"), `CONSENTIMENTO_AUSENTE`, `CANDIDATO_JA_NA_LISTA`, `FILA_VAZIA`, `SEM_VAGA_PARA_INCLUIR`; após o erro a tela recarrega a fila.

## 5. Contrato, regras e códigos de erro

Operações 12 a 15; erros da seção 5.

## 6. Testes

Componente: botão correto por vaga, lista ordenada, Incluir próximo com removidos, perfis, cada 409, ficha com posição.

## 7. Critérios de aceite

- [ ] Colocar na lista de espera só aparece sem vagas; a lista mostra posição e data.
- [ ] Incluir próximo funciona e mostra quem saiu da vez.
- [ ] Os erros 409 mostram a mensagem da regra.

## 8. Cuidados e fora de escopo

- A posição vem da API; a tela não recalcula.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF29** (interface Web; requisitos relacionados: RF07, RF08, RF09, RF10, RF11): “Manter uma lista de espera de candidatos elegíveis e com consentimento registrado quando o estudo atingir o limite de vagas.”

### 9.2 Critério de aceite do PBI (planejamento)

> a entrada exige elegibilidade e consentimento; a lista é ordenada pela data de entrada; a inclusão é feita por usuário autorizado, na ordem; antes de incluir, o sistema verifica de novo as pré-condições do RF11; o candidato mantém o cadastro ao mudar de situação.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 12 | RF29: a entrada na lista exige elegibilidade e consentimento; a inclusão segue a ordem de entrada. Quem deixa de cumprir as pré-condições sai da vez, sem perder o cadastro | T227 a T231 |

### 9.4 Texto original da task no planejamento

> **T230 · Telas da lista de espera.** Primeiro ofereça Colocar na lista de espera quando as vagas estiverem esgotadas. Depois crie a lista ordenada, com posição e data de entrada, e a ação Incluir próximo. Em seguida mostre a situação na ficha do candidato. Por fim, trate os erros 409 com a mensagem da regra.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
