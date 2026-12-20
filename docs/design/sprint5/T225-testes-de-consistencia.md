# T225 · Testes de consistência

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 4h · **Prazo:** Qua 03/02  
> **Depende de:** T221, T223  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir os filtros com testes de consistência: cenário com cancelamento, reagendamento e retirada, comparação entre painel, relatório e CSV para várias combinações de filtros, e testes de componente.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `RelatorioPainelConsistenciaTest` (Sprint 4) compara painel, relatório e CSV sem filtro; `docs/sprint5/indicadores.md` traz o exemplo numérico.
- Banco: H2 e PostgreSQL (perfil de CI).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/FiltroConsistenciaTest.java` | Criar | Painel × relatório × CSV com filtros |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/FiltroDeAcompanhamentoTest.java` | Alterar | Regras |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/FiltrosEndpointTest.java` | Alterar | Parâmetros inválidos |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RelatorioPainelConsistenciaTest.java` | Conferir | Regressão sem filtro |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/painel/PainelEstudo.test.tsx` | Alterar | Componente |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/relatorio/RelatorioPage.test.tsx` | Alterar | Componente |
| `web/ClinicalStudyPB/src/componentes/FiltroAcompanhamento.test.tsx` | Alterar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T225-NN`) precisam estar atendidos para a task ser concluída.

### Cenário
- **RQ-T225-01** Montar um estudo com participantes ativos e **um retirado**, visitas `REALIZADA`, `AUSENTE`, `AGENDADA` futura e atrasada, **uma visita cancelada pela retirada**, **uma visita reagendada duas vezes** e **uma não agendada**, em datas diferentes.
- **RQ-T225-02** Os totais esperados vêm da tabela de `indicadores.md` (T220) e estão escritos no teste, não calculados pelo código testado.

### Comparação
- **RQ-T225-03** Para uma matriz de combinações (sem filtro; só período; só uma situação; várias situações; período + situação; período sem dados; período de um dia; limites inclusivos): **o total do painel = o do relatório = a quantidade de linhas do CSV** para cada número que o filtro afeta; números que o filtro de situação não afeta são **iguais** com e sem ele.
- **RQ-T225-04** A visita reagendada duas vezes aparece **uma vez** em cada número; a cancelada pela retirada é `canceladas`, não `pendentes`.

### Erros e componentes
- **RQ-T225-05** Período invertido, data inválida e situação desconhecida em cada um dos quatro endpoints (400 `PARAMETRO_INVALIDO`).
- **RQ-T225-06** Componentes: filtro (URL, validação), painel (links filtrados, zero), relatório (filtro herdado, retirado identificado, vazio, impressão).

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções; `docs/sprint5/indicadores.md`.

## 6. Testes

`./mvnw verify` (H2 e PostgreSQL) e `npm test`; a matriz de combinações é parametrizada.

## 7. Critérios de aceite

- [ ] Painel, relatório e CSV batem para todas as combinações testadas.
- [ ] O cenário com cancelamento, reagendamento e retirada está coberto.

## 8. Cuidados e fora de escopo

- Nunca calcular o esperado com o mesmo código da aplicação.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T225 · Testes de consistência.** Escreva os testes junto com o código. Primeiro monte um cenário com cancelamento, reagendamento e retirada. Depois compare painel, relatório e CSV para várias combinações de filtros. Por fim, escreva os testes de componente.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
