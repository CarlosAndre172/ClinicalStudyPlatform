# T190 · Testes de backend, web e app

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 4h · **Prazo:** Sex 08/01  
> **Depende de:** T188, T189  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir a decisão de reagendamento com testes de regra, de endpoint com transação real, de permissões e de componente na web e no app.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AtendimentoSolicitacaoServiceTest`, `AtendimentoTransacaoTest`, `SolicitacaoEndpointTest`, `SolicitacaoIsolamentoEndpointTest` e `SolicitacaoConcorrenciaTest` precisam trocar o decisor; `CenarioSolicitacao` monta pedidos.
- `AbaSolicitacoes.test.tsx`, `DialogoAtender.test.tsx`, `DialogoRecusar.test.tsx` na web; testes de `CartaoSolicitacao` e `app/pedidos` no app.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AtendimentoSolicitacaoServiceTest.java` | Alterar | Matriz de regras |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AtendimentoTransacaoTest.java` | Alterar | Reversão e decisão simultânea |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/SolicitacaoEndpointTest.java` | Alterar | Todos os status; pesquisador decide |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/SolicitacaoIsolamentoEndpointTest.java` | Alterar | Outro estudo e coordenador |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/HistoricoHorarioEndpointTest.java` | Criar | Operação 5 |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/support/CenarioSolicitacao.java` | Alterar | Pesquisador do estudo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/AbaSolicitacoes.test.tsx` | Alterar | Ações por papel |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/DialogoAtender.test.tsx` | Alterar | Conflito e janela |
| `mobile/ClinicalStudyPB/src/components/__tests__/CartaoSolicitacao.test.tsx` | Alterar | Decisão e horário vigente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T190-NN`) precisam estar atendidos para a task ser concluída.

### Backend: regra e transação
- **RQ-T190-01** Aprovação com **conflito** (409, nada gravado), com participante **retirado**, com pedido **já respondido**, **fora da janela**, **no passado**, estudo **encerrado**; recusa **sem justificativa** (400 `RESPOSTA_OBRIGATORIA`).
- **RQ-T190-02** **Decisão simultânea** (aprovar × recusar e aprovar × aprovar): um sucesso e um 409, sem 500; aprovação contra desfecho simultâneo sem estado misto (sem `@Transactional`, PostgreSQL do CI).
- **RQ-T190-03** A aprovação grava histórico `PEDIDO`, limpa a confirmação e responde o pedido; a falha de qualquer verificação não grava nada (consulta ao banco).

### Backend: permissões
- **RQ-T190-04** O **coordenador** não decide (403) e o **pesquisador de outro estudo** não decide (404), em atender e recusar; o pesquisador do estudo decide; o coordenador continua efetivando a retirada legada.
- **RQ-T190-05** Histórico de horários (operação 5): 200 para pesquisador do estudo e coordenador; 404 para quem não tem acesso; 403 para o participante.
- **RQ-T190-06** Operação 6 (`conflitos`): com e sem conflito, `dataHora` ausente (400) e estudo de outro pesquisador (404).

### Web e app
- **RQ-T190-07** Web: aba por papel (pesquisador decide, coordenador consulta), diálogo Atender com aviso de conflito e 409 mantendo os valores, diálogo Recusar com justificativa curta, histórico com e sem linhas.
- **RQ-T190-08** App: cartão de pedido pendente, aprovado e recusado com o horário vigente; atualização ao focar e ao puxar.

### Cobertura
- **RQ-T190-09** Registrar no Pull Request a cobertura de `AtendimentoSolicitacaoService`, `HistoricoHorarioService` e `ConflitoDeHorarioService`.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções e a matriz de permissões (T172).

## 6. Testes

Os itens acima; `./mvnw verify` (com o perfil PostgreSQL) e `npm test` na web e no app.

## 7. Critérios de aceite

- [ ] Suítes verdes e a transação comprovada por teste.
- [ ] Coordenador e pesquisador de outro estudo não decidem.

## 8. Cuidados e fora de escopo

- Testes de transação e concorrência sem `@Transactional`, com limpeza no `@AfterEach`.
- Ajustar, não apagar, os testes da Sprint 4 que presumiam o coordenador como decisor.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF24** (interface Web/Mobile; requisitos relacionados: RF12, RF18, RF19, RF23): “Permitir ao pesquisador analisar solicitações de reagendamento, aprovar um novo horário ou recusar com justificativa. O participante deve consultar a decisão no aplicativo.”

### 9.2 Critério de aceite do PBI (planejamento)

> o horário original vale enquanto o pedido está pendente; a aprovação exige participante ativo e ausência de conflito; o horário anterior fica no histórico; a recusa exige justificativa; cada pedido recebe só uma decisão; o app mostra a decisão e o horário vigente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T190 · Testes de backend, web e app.** Escreva os testes junto com o código. Primeiro teste aprovação com conflito, participante retirado, pedido já respondido, recusa sem justificativa e decisão simultânea. Depois teste permissões: coordenador e pesquisador de outro estudo não decidem. Por fim, escreva os testes de componente da web e do app.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
