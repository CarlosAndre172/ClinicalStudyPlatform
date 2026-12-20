# T187 · Regras de aprovação e recusa

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 4h · **Prazo:** Ter 05/01  
> **Depende de:** T186  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Alterar o serviço de atendimento para o novo decisor e as novas verificações (pedido pendente, participante ativo, estudo em recrutamento ou execução, janela, conflito), trocar o horário, gravar o histórico e responder o pedido na mesma transação, recusar com justificativa e garantir uma única decisão sob concorrência.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AtendimentoSolicitacaoService.atender(solicitacaoId, dataHora, usuarioId)` e `recusar(...)` (Sprint 4, T130): projeção dos ids, bloqueio participação → visita → solicitação, `AgendamentoService.reagendar` e fechamento do pedido. `RegraSolicitacao` guarda as regras do pedido.
- Já existem `SOLICITACAO_JA_RESPONDIDA`, `TIPO_DE_SOLICITACAO_INCOMPATIVEL`, `RETIRADA_NAO_PODE_SER_RECUSADA`, `RESPOSTA_OBRIGATORIA`, `PARTICIPANTE_RETIRADO`, `DATA_FORA_DA_JANELA` e `DATA_NO_PASSADO`.
- T180 entrega `ConflitoDeHorarioService`; T186 entrega `HistoricoHorarioService`; a ordem de bloqueio é conta → participação → visita → solicitação.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AtendimentoSolicitacaoService.java` | Alterar | `atender` e `recusar` com o decisor e as verificações |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AgendamentoVisitaService.java` | Alterar | Origem `PEDIDO` e solicitação no histórico |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/SolicitacaoController.java` | Alterar | Operação 6 (`conflitos`) e autorização por estudo |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ConflitoDeHorarioService.java` | Alterar | `verificarSemLancar` (devolve a visita em conflito) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/SolicitacaoParticipanteRepository.java` | Alterar | Projeção com a conta e o estudo |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AtendimentoSolicitacaoServiceTest.java` | Alterar | Matriz |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AtendimentoTransacaoTest.java` | Alterar | Reversão e concorrência |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T187-NN`) precisam estar atendidos para a task ser concluída.

### Aprovação
- **RQ-T187-01** `atender` verifica, **nesta ordem** (seção 5 das convenções): solicitação existe (404) → tipo `REAGENDAMENTO` (`TIPO_DE_SOLICITACAO_INCOMPATIVEL`) → `PENDENTE` (`SOLICITACAO_JA_RESPONDIDA`) → participação **ativa** (`PARTICIPANTE_RETIRADO`) → estudo em **recrutamento ou execução** → data **dentro da janela** da visita prevista (regra 4) → não no passado → **sem conflito** (RF23).
- **RQ-T187-02** Na **mesma transação**: trocar o horário (`reagendarVisita`), gravar o histórico com origem `PEDIDO` e a solicitação, limpar `presencaConfirmadaEm`, marcar o pedido `ATENDIDA` com quem respondeu (o pesquisador) e quando.
- **RQ-T187-03** Bloqueio na ordem **conta → participação → visita → solicitação**, com os ids obtidos por projeção **antes** de bloquear e leitura do estado **depois**.

### Recusa
- **RQ-T187-04** `recusar` exige pedido de reagendamento (retirada: `RETIRADA_NAO_PODE_SER_RECUSADA`) → `PENDENTE` → resposta de 5 a 500 caracteres após `trim` (`RESPOSTA_OBRIGATORIA`); **não altera** a visita nem o histórico.

### Decisor e visibilidade
- **RQ-T187-05** O usuário que decide é o **pesquisador do estudo** (T185); `respondidoPor` e o autor do histórico guardam o pesquisador.
- **RQ-T187-06** A operação 6 (`GET /api/solicitacoes/{id}/conflitos?dataHora=`) usa `ConflitoDeHorarioService.verificarSemLancar` e devolve `conflita` e a `visitaEmConflito`; **não grava** nada e não bloqueia linhas.

### Concorrência
- **RQ-T187-07** Duas decisões simultâneas para o mesmo pedido (aprovar e aprovar, aprovar e recusar) dão **um sucesso e um 409** `SOLICITACAO_JA_RESPONDIDA`; aprovar contra um desfecho da visita no mesmo instante não deixa estado misto nem 500.
- **RQ-T187-08** A falha em qualquer verificação desfaz tudo: o pedido segue `PENDENTE`, a visita mantém data e confirmação e **nenhuma linha de histórico** é gravada.

## 5. Contrato, regras e códigos de erro

Operações 5 e 6 e erros da seção 5 das convenções; regras 3, 4, 5 e 6 do planejamento; ajustes 12, 13 e 14.

## 6. Testes

Serviço (Mockito, `Clock` fixo): cada verificação na ordem, caminho feliz com histórico e confirmação limpa. Transação real (`AtendimentoTransacaoTest`, sem `@Transactional`): reversão total e concorrência. A matriz completa e os testes de web e app são da T190.

## 7. Critérios de aceite

- [ ] A aprovação troca o horário, grava o histórico e responde o pedido, tudo ou nada.
- [ ] A recusa exige justificativa e não altera a visita; só uma decisão por pedido.
- [ ] O coordenador não decide; o pesquisador do estudo, sim.

## 8. Cuidados e fora de escopo

- Não capturar a exceção do reagendamento dentro da transação.
- Não duplicar as regras de janela e de conflito: chamar os serviços existentes.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF24** (interface Web/Mobile; requisitos relacionados: RF12, RF18, RF19, RF23): “Permitir ao pesquisador analisar solicitações de reagendamento, aprovar um novo horário ou recusar com justificativa. O participante deve consultar a decisão no aplicativo.”

### 9.2 Critério de aceite do PBI (planejamento)

> o horário original vale enquanto o pedido está pendente; a aprovação exige participante ativo e ausência de conflito; o horário anterior fica no histórico; a recusa exige justificativa; cada pedido recebe só uma decisão; o app mostra a decisão e o horário vigente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 4 | RF23 e RF24: a janela da visita prevista (RF12) continua valendo no agendamento, no reagendamento e na aprovação | T180, T187 |
| 5 | RF24: quem decide o reagendamento passa a ser o pesquisador do estudo (hoje é o coordenador), que aprova com novo horário ou recusa com justificativa de 5 a 500 caracteres. O coordenador consulta | T185 a T189 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T187 · Regras de aprovação e recusa.** Primeiro altere o serviço de atendimento para exigir pedido pendente, participante ativo, estudo em recrutamento ou execução, data dentro da janela e sem conflito (RF23). Depois, na mesma transação, troque o horário, grave o histórico, limpe a confirmação de presença e responda o pedido. Em seguida implemente a recusa com justificativa obrigatória, sem alterar a visita. Por fim, garanta uma única decisão sob concorrência.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
