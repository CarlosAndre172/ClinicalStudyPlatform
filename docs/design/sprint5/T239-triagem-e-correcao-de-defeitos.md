# T239 · Triagem e correção de defeitos

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 5h · **Prazo:** Sex 12/02  
> **Depende de:** T235, T236, T237  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Registrar como Bug no Azure Boards cada falha, ligada à task de origem e com severidade, corrigir os críticos até o congelamento de código chamando o dono do PBI e listar os problemas conhecidos com justificativa.

## 2. Contexto: o que já existe e deve ser reaproveitado

- As entradas são as falhas das T235 a T238 e qualquer defeito achado no uso; a Sprint 4 usou `docs/sprint4/problemas-conhecidos-release2.md` e `docs/testes/registro-de-defeitos.md`.
- Congelamento de código: anunciado na T240; depois só entra correção de crítico aprovada pelo PO.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `Azure Boards` | Registrar | Um Bug por falha, ligado à task de origem |
| `docs/testes/registro-de-defeitos.md` | Alterar | Defeitos da Release 3 |
| `docs/sprint5/problemas-conhecidos-release3.md` | Criar | Lista com justificativa |
| `docs/rastreabilidade/rastreabilidade-erros-e-alteracoes.md` | Alterar | Bug → task → commit |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T239-NN`) precisam estar atendidos para a task ser concluída.

### Registro
- **RQ-T239-01** Cada falha vira **um Bug** no Azure Boards com: título, passos para reproduzir, resultado esperado e obtido, ambiente, evidência (log, captura, run do CI), **task de origem** (ligação) e **severidade** (Crítica: perde dado, trava o fluxo principal ou fere regra de negócio/segurança; Alta; Média; Baixa).
- **RQ-T239-02** `docs/testes/registro-de-defeitos.md` espelha a lista (id, task, severidade, situação, commit da correção).

### Correção dos críticos
- **RQ-T239-03** Os **críticos** são corrigidos até o congelamento de código, **chamando o dono do PBI** de origem para revisar o Pull Request; correção sem teste de regressão não é aceita; ligar commit ↔ Bug na rastreabilidade.
- **RQ-T239-04** Altas e menores são corrigidas se couberem no prazo e não arriscarem a estabilidade; o PO decide o que fica.

### Problemas conhecidos
- **RQ-T239-05** `docs/sprint5/problemas-conhecidos-release3.md` lista cada defeito aberto: sintoma, severidade, **justificativa** de não ter sido corrigido (risco, prazo, decisão do PO), contorno e o item de backlog criado.
- **RQ-T239-06** Nenhum crítico aberto na Release; se houver, a entrega é discutida com o PO antes do congelamento.

## 5. Contrato, regras e códigos de erro

Processo da Sprint; regra de congelamento (T233 e T240).

## 6. Testes

Cada correção vem com o teste que a prova; os testes do CI verdes no commit final.

## 7. Critérios de aceite

- [ ] Cada falha tem Bug registrado, ligado à task e com severidade.
- [ ] Os críticos foram corrigidos antes do congelamento, com o dono do PBI chamado.
- [ ] Os problemas conhecidos estão listados com justificativa.

## 8. Cuidados e fora de escopo

- Não esconder defeito: o que não foi corrigido fica na lista.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- Estratégia de testes (seção 7): “Cobertura mínima de **80% das linhas do código de negócio do backend**”, “Testes automatizados de componentes nas interfaces web e mobile” e “Pelo menos um fluxo E2E automatizado na web e um no mobile”.
- Entregas (seção 10): “Os requisitos de releases anteriores devem continuar funcionando.” Vale para RF01 a RF31.

### 9.2 Critério de aceite do PBI (planejamento)

> RF01 a RF31 passam na regressão; a migração preserva os dados de um banco da Release 2; há E2E na web e no app; a cobertura de linhas do código de negócio do backend está em 80% ou mais; o sistema sobe em clone limpo; os defeitos críticos estão corrigidos.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T239 · Triagem e correção de defeitos.** Primeiro registre como Bug no Azure Boards cada falha, ligada à task de origem e com severidade. Depois corrija os críticos até o congelamento de código, chamando o dono do PBI. Por fim, liste os problemas conhecidos com justificativa.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
