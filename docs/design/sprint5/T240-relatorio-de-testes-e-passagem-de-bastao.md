# T240 · Relatório de testes e passagem de bastão

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 2h · **Prazo:** Sex 12/02  
> **Depende de:** T238, T239  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Consolidar em `docs/testes/release3.md` os testes por nível, os resultados, a cobertura e as evidências, entregar a I2 o relatório, os problemas conhecidos e o commit candidato e anunciar o congelamento de código.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `docs/testes/release2.md` e `matriz-regressao-release2.md` são o modelo; as evidências vêm das T234 a T239.
- O commit candidato é o commit da `main` que vira a tag `release3` (T246).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/testes/release3.md` | Criar | Relatório de testes da Release 3 |
| `docs/testes/matriz-regressao-release3.md` | Alterar | Resultado final |
| `docs/sprint5/problemas-conhecidos-release3.md` | Conferir | Lista final |
| `docs/sprint5/bastao-pbi-42.md` | Criar | Nota para I2 com o commit candidato |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T240-NN`) precisam estar atendidos para a task ser concluída.

### Relatório `release3.md`
- **RQ-T240-01** Mesma estrutura do `release2.md`: cabeçalho (release, sprints 5, data, commit), escopo (RF01 a RF31), **testes por nível** (unidade, serviço, endpoint, migração, contrato OpenAPI, componente web, componente do app, E2E web, E2E mobile) com **quantidade e resultado**, **cobertura** (JaCoCo e a da web/app), **evidências** (links dos runs do CI, capturas, relatório Playwright e Maestro), matriz de regressão, **defeitos** (abertos e corrigidos) e conclusão.
- **RQ-T240-02** Todo número vem de execução registrada (nada estimado); os pontos **não validados** são ditos como tais.

### Entrega a I2
- **RQ-T240-03** `docs/sprint5/bastao-pbi-42.md`: o relatório, os problemas conhecidos, o **commit candidato** (hash completo) com o CI verde e a lista do que a documentação (PBI-43) deve citar.

### Congelamento de código
- **RQ-T240-04** Anunciar (canal e hora combinados na reunião) o **congelamento de código**: a partir daí **não** entra mais nada na `main` exceto correção de crítico aprovada pelo PO; registrar data e hora no relatório.

## 5. Contrato, regras e códigos de erro

Estrutura de `docs/testes/release2.md`.

## 6. Testes

Sem código. Conferência: todo número do relatório tem fonte (run, arquivo ou captura).

## 7. Critérios de aceite

- [ ] O relatório cobre testes por nível, resultados, cobertura e evidências.
- [ ] Relatório, problemas conhecidos e commit candidato entregues a I2.
- [ ] Congelamento de código anunciado.

## 8. Cuidados e fora de escopo

- Relatório honesto: falha e lacuna entram como estão.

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

> **T240 · Relatório de testes e passagem de bastão.** Primeiro consolide em docs/testes/release3.md os testes por nível, resultados, cobertura e evidências. Depois entregue a I2 o relatório, os problemas conhecidos e o commit candidato. Por fim, anuncie o congelamento de código.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
