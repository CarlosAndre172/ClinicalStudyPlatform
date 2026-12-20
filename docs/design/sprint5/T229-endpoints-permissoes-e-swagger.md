# T229 · Endpoints, permissões e Swagger

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 3h · **Prazo:** Sex 05/02  
> **Depende de:** T228  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Expor listar, entrar, remover e incluir o próximo da lista de espera, com escrita para o coordenador, documentar os códigos de erro (há vaga, sem consentimento, fora da ordem) e atualizar o contrato e o Swagger.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Operações 12 a 15 das convenções; `Permissoes.ESCRITA_RECRUTAMENTO` (COORDENADOR) para escrever e `LEITURA` para listar; autorização por estudo (T172/T173).
- `ParticipacaoController` (`/api/estudos/{estudoId}/participantes`) é o modelo de controlador do recrutamento.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint5.yaml` | Alterar | Operações 12 a 15; `EntradaListaEsperaResponse`, `InclusaoDaListaResponse` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/ListaEsperaController.java` | Criar | Quatro operações |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/EntradaListaEsperaRequest.java` | Criar | `candidatoId` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/EntradaListaEsperaResponse.java` | Criar | Record |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/InclusaoDaListaResponse.java` | Criar | Record |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ListaEsperaEndpointTest.java` | Criar | Status e perfis |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint5Test.java` | Alterar | Operações 12 a 15 (total 15) |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T229-NN`) precisam estar atendidos para a task ser concluída.

### Operações
- **RQ-T229-01** `GET /api/estudos/{estudoId}/lista-espera`: 200, entradas **ativas** em ordem de fila com `posicao` (1, 2, …), candidato (código e nome), `entrouEm` e `responsavelNome`; leitura para pesquisador e coordenador do estudo; lista vazia sem fila; `?incluindoEncerradas=true` devolve também as encerradas (para o histórico).
- **RQ-T229-02** `POST` (corpo `{candidatoId}`): **201** `EntradaListaEsperaResponse`; erros 404, 409 (`ESTUDO_FORA_DE_RECRUTAMENTO`, `CANDIDATO_JA_INCLUIDO`, `CANDIDATO_JA_NA_LISTA`, `LISTA_ESPERA_SEM_LIMITE_ATINGIDO`, `CANDIDATO_NAO_ELEGIVEL`, `CONSENTIMENTO_AUSENTE`).
- **RQ-T229-03** `DELETE .../{entradaId}`: **204**; entrada inexistente, de outro estudo ou já encerrada → 404.
- **RQ-T229-04** `POST .../incluir-proximo` (sem corpo): **201** `InclusaoDaListaResponse` (`participacao` e `removidosDaVez`); erros 409 `FILA_VAZIA`, `SEM_VAGA_PARA_INCLUIR`, `ESTUDO_FORA_DE_RECRUTAMENTO`.

### Permissões
- **RQ-T229-05** Escrita (entrar, remover, incluir): **COORDENADOR** com vínculo no estudo; pesquisador lê (403 na escrita); participante e admin 403; coordenador de outro estudo 404.

### Documentação dos erros
- **RQ-T229-06** O contrato lista, por operação, os códigos e exemplos de `ErroResponse`: **há vaga** (`LISTA_ESPERA_SEM_LIMITE_ATINGIDO`), **sem consentimento** (`CONSENTIMENTO_AUSENTE`), **fora da ordem** (`FORA_DA_ORDEM_DA_FILA`, também na inclusão direta `POST .../participantes`), fila vazia, sem vaga para incluir, já na lista.
- **RQ-T229-07** `ContratoOpenApiSprint5Test` passa a contar **15** operações novas; Swagger conferido.

## 5. Contrato, regras e códigos de erro

Operações 12 a 15 e DTOs (seções 2 e 4.1); códigos da seção 5.

## 6. Testes

`ListaEsperaEndpointTest`: todos os status e perfis; contrato e Swagger.

## 7. Critérios de aceite

- [ ] As quatro operações estão expostas, com escrita só do coordenador.
- [ ] Os códigos de erro estão documentados no contrato.

## 8. Cuidados e fora de escopo

- O `GET` não expõe dados clínicos do candidato além de código e nome.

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
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T229 · Endpoints, permissões e Swagger.** Primeiro exponha listar, entrar, remover e incluir o próximo, com escrita para o coordenador. Depois documente os códigos de erro (há vaga, sem consentimento, fora da ordem). Por fim, atualize o contrato e o Swagger.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
