# T238 · Cobertura, permissões e clone limpo

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 3h · **Prazo:** Sex 12/02  
> **Depende de:** T236  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Conferir a regra de 80% de cobertura no JaCoCo e completar lacunas com os donos, revisar a matriz de permissões contra os endpoints, clonar o repositório e seguir o README do zero e registrar o resultado.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `pom.xml`: `jacoco.cobertura.minima=0.80`, `jacoco.haltOnFailure=false` (a regra roda, mas não derruba o build).
- `docs/sprint5/matriz-de-permissoes.md` (T172) é a matriz de permissões; o teste de contrato do Swagger conhece as operações.
- Na Sprint 4 o clone limpo foi `docs/sprint4/clone-limpo-release2.md`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/pom.xml` | Conferir | Regra de 80% e `haltOnFailure` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/MatrizDePermissoesTest.java` | Criar | Todo endpoint tem linha na matriz e o teste confere o perfil |
| `docs/sprint5/matriz-de-permissoes.md` | Alterar | Revisão contra os endpoints |
| `docs/sprint5/clone-limpo-release3.md` | Criar | Registro do clone limpo |
| `README.md` | Alterar | Correções achadas no clone limpo |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T238-NN`) precisam estar atendidos para a task ser concluída.

### Cobertura
- **RQ-T238-01** Rodar `./mvnw verify` e abrir o relatório JaCoCo: **cobertura de linhas e de ramos do pacote por pacote** versus a regra de 80%; listar cada classe abaixo do limite, o dono e a decisão (cobrir, ou justificar a exclusão); completar as lacunas **com os donos** dos PBIs 33 a 41.
- **RQ-T238-02** Decidir com o PO e registrar se `jacoco.haltOnFailure` passa a `true` na Release 3 (a regra deixa de ser informativa); se sim, o build já deve passar.
- **RQ-T238-03** Cobertura da web e do app (Vitest/Jest) registrada também, sem limite novo.

### Matriz de permissões
- **RQ-T238-04** `MatrizDePermissoesTest` percorre **todas** as rotas `/api/**` (via `RequestMappingHandlerMapping`) e confere: cada uma tem linha na matriz, o perfil da anotação `@PreAuthorize` bate com a matriz e a regra por estudo (404/403) é a documentada; rota nova sem linha **falha** o teste.
- **RQ-T238-05** Corrigir a matriz (ou o endpoint) a cada divergência, avisando o dono; as 15 operações novas (seção 2 das convenções) estão na matriz.

### Clone limpo
- **RQ-T238-06** Clonar o repositório em uma pasta nova, **seguir apenas o README** (docker compose, contas de demonstração, testes, Swagger, app) e anotar cada falha de instrução; corrigir o README.
- **RQ-T238-07** Registrar em `docs/sprint5/clone-limpo-release3.md`: máquina, versões, comandos, tempo, resultado e correções.

## 5. Contrato, regras e códigos de erro

Matriz de permissões (T172); seção 3 das convenções.

## 6. Testes

`./mvnw verify` com JaCoCo; `MatrizDePermissoesTest`; clone limpo com `docker compose up --build -d --wait`.

## 7. Critérios de aceite

- [ ] A regra de 80% foi conferida e as lacunas tratadas.
- [ ] A matriz bate com os endpoints, comprovado por teste.
- [ ] O clone limpo seguiu o README do zero e o resultado está registrado.

## 8. Cuidados e fora de escopo

- Não excluir classes da cobertura só para atingir o número.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- Estratégia de testes (seção 7): “Cobertura mínima de **80% das linhas do código de negócio do backend**”, “Testes automatizados de componentes nas interfaces web e mobile” e “Pelo menos um fluxo E2E automatizado na web e um no mobile”.
- Entregas (seção 10): “Os requisitos de releases anteriores devem continuar funcionando.” Vale para RF01 a RF31.

### 9.2 Critério de aceite do PBI (planejamento)

> RF01 a RF31 passam na regressão; a migração preserva os dados de um banco da Release 2; há E2E na web e no app; a cobertura de linhas do código de negócio do backend está em 80% ou mais; o sistema sobe em clone limpo; os defeitos críticos estão corrigidos.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T238 · Cobertura, permissões e clone limpo.** Primeiro confira a regra de 80% no JaCoCo e complete lacunas com os donos. Depois revise a matriz de permissões contra os endpoints. Em seguida clone o repositório e siga o README do zero. Por fim, registre o resultado.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
