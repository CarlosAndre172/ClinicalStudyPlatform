# T217 · Correções e consultas na versão original

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 2h · **Prazo:** Qua 27/01  
> **Depende de:** T214, T216  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Conferir que corrigir um resultado antigo aplica os limites da versão dele, revisar relatório e histórico para não misturarem unidades e registrar os ajustes.

## 2. Contexto: o que já existe e deve ser reaproveitado

- T207/T214: a correção valida pela versão do resultado; `RelatorioService`, `ExportadorCsv` e `HistoricoParticipanteService` listam resultados.
- Cenário típico: versão 1 (mmHg, 60 a 200) e versão 2 (mmHg, 40 a 220): resultado antigo de 210 não pode ser "corrigido" para 215 com os limites da versão 2.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/CorrecaoResultadoService.java` | Conferir | Versão do resultado |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/RelatorioService.java` | Conferir | Unidade e versão por resultado |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ExportadorCsv.java` | Conferir | Colunas `versao` e `unidade` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/HistoricoParticipanteService.java` | Conferir | Unidade da versão |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoNaVersaoOriginalTest.java` | Criar | Cenário completo |
| `docs/sprint5/versoes-de-definicao.md` | Criar | Regras de versão e ajustes feitos |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T217-NN`) precisam estar atendidos para a task ser concluída.

### Correção na versão original
- **RQ-T217-01** Corrigir um resultado da versão 1 depois de existir a versão 2 valida **pelos limites e pela unidade da versão 1** e mantém `versao_definicao_id` = versão 1; a `CorrecaoResultado` grava a mesma versão.
- **RQ-T217-02** Teste: valor aceito pela versão 2 e recusado pela 1 → recusado (`VALOR_FORA_DOS_LIMITES` com o intervalo da versão 1 na mensagem).

### Sem mistura de unidades
- **RQ-T217-03** Relatório, CSV e histórico mostram a **unidade da versão** de cada resultado e a coluna da versão; se a atividade mudou de unidade entre versões (mmHg → kPa), não somam nem agregam valores de versões com unidades diferentes (qualquer agregação futura agrupa por versão).
- **RQ-T217-04** O CSV ganha as colunas `versao` e `unidade` **ao final** (compatibilidade com leitores existentes); o formato anterior das demais colunas não muda.

### Registro
- **RQ-T217-05** Registrar em `docs/sprint5/versoes-de-definicao.md` o que foi conferido e cada ajuste (com o teste que o prova).

## 5. Contrato, regras e códigos de erro

Campos de versão nos resultados (seção 4.2); regra 11 do planejamento.

## 6. Testes

`CorrecaoNaVersaoOriginalTest` (correção, relatório, CSV, histórico com duas versões e unidades diferentes); `RelatorioPainelConsistenciaTest` continua passando.

## 7. Critérios de aceite

- [ ] A correção de resultado antigo usa os limites da versão dele.
- [ ] Relatório e histórico não misturam unidades; ajustes registrados.

## 8. Cuidados e fora de escopo

- Mudança de colunas do CSV: só acrescentar ao final.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF30** (interface Web; requisitos relacionados: RF06, RF14, RF26, RF27): “Permitir criar novas versões das definições de avaliações, preservando a associação dos resultados anteriores à versão utilizada no registro.”

### 9.2 Critério de aceite do PBI (planejamento)

> uma definição já utilizada evolui por nova versão; versões anteriores ficam inalteradas; cada resultado identifica a versão; novos resultados usam a versão vigente; consultas históricas mostram a unidade e os limites da versão original; correções respeitam essa versão.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 11 | RF30: toda definição existente vira a versão 1 e os resultados existentes apontam para ela. Só o pesquisador cria versão, e a anterior não pode ser editada | T213 a T217 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T217 · Correções e consultas na versão original.** Primeiro confira que corrigir um resultado antigo aplica os limites da versão dele. Depois revise relatório e histórico para não misturarem unidades. Por fim, registre os ajustes.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
