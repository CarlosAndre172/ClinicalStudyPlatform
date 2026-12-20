# T186 · Histórico de horários e migration

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 5h · **Prazo:** Ter 05/01  
> **Depende de:** T185  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar o histórico de horários da visita (entidade, migration e serviço), gravá-lo em todo reagendamento, inclusive o direto do RF12, e expor a consulta.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AgendamentoVisitaService.reagendarVisita(visita, novaData, usuario)` é o **único** ponto em que a data da visita muda (RF12 direto e atendimento do RF19): gravar o histórico ali cobre os dois caminhos.
- A visita mantém o mesmo identificador (regra 6). Reagendamentos feitos antes da migration não têm histórico.
- `SolicitacaoParticipante` (Sprint 4) é a origem do reagendamento por pedido.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_35_1__visit_schedule_history.sql` | Criar | Tabela e índice |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/OrigemDoReagendamento.java` | Criar | `COORDENADOR`, `PEDIDO` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/HistoricoHorarioVisita.java` | Criar | Entidade |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/HistoricoHorarioVisitaRepository.java` | Criar | Por visita, mais recente primeiro |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/HistoricoHorarioService.java` | Criar | `registrar` e `listar` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AgendamentoVisitaService.java` | Alterar | `reagendarVisita` grava o histórico (com a origem) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/VisitaAgendadaController.java` | Alterar | Operação 5 (`historico-horarios`) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/HistoricoHorarioResponse.java` | Alterar | Mapeamento |
| `docs/sprint5/historico-de-horarios.md` | Criar | Regra e limitação dos reagendamentos antigos |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/HistoricoHorarioServiceTest.java` | Criar | Gravação e listagem |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/MigracaoHistoricoHorariosTest.java` | Criar | Migration |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T186-NN`) precisam estar atendidos para a task ser concluída.

### Modelo
- **RQ-T186-01** `OrigemDoReagendamento`: `COORDENADOR` (reagendamento direto, RF12) e `PEDIDO` (aprovação de pedido do participante, RF19/RF24).
- **RQ-T186-02** `HistoricoHorarioVisita`: `id`, `visitaAgendada`, `horarioAnterior`, `horarioNovo`, `origem`, `solicitacao` (opcional, só em `PEDIDO`), `autor` (`Usuario`) e `criadoEm`. Sem atualização nem exclusão.
- **RQ-T186-03** `V8_35_1__visit_schedule_history.sql`: tabela `historico_horarios_visita`, FKs `ON DELETE RESTRICT`, `CHECK (origem IN ('COORDENADOR', 'PEDIDO'))`, `CHECK (origem <> 'PEDIDO' OR solicitacao_id IS NOT NULL)` e índice por `visita_agendada_id`.

### Gravação
- **RQ-T186-04** `reagendarVisita` recebe a origem (e a solicitação, quando houver), grava `horarioAnterior` = data **antes** da troca e `horarioNovo`, na **mesma transação** da mudança; se a troca falha, nada é gravado.
- **RQ-T186-05** O reagendamento direto do RF12 grava a origem `COORDENADOR`; a aprovação do pedido (T187) grava `PEDIDO`. Quando a data não muda (mesmo horário), **não** grava linha.
- **RQ-T186-06** O primeiro agendamento **não** é histórico (não há horário anterior): só mudanças.

### Consulta
- **RQ-T186-07** Operação 5: `GET /api/visitas-agendadas/{id}/historico-horarios`, `Permissoes.LEITURA` + vínculo (404 sem acesso), lista do mais recente ao mais antigo, com o nome do autor. O participante **não** acessa (o app não mostra o histórico).

### Limitação documentada
- **RQ-T186-08** Registrar em `docs/sprint5/historico-de-horarios.md` que **reagendamentos anteriores à migração não têm histórico** (a visita pode ter mudado de data sem linha); a tela mostra "Sem alterações registradas" nesse caso, nunca "nunca foi reagendada".

## 5. Contrato, regras e códigos de erro

Seção 4.1 das convenções (`HistoricoHorarioResponse`), seção 6 (`V8_35_1`) e a operação 5; regra 6 do planejamento.

## 6. Testes

`HistoricoHorarioServiceTest`: reagendamento direto grava `COORDENADOR`; falha no reagendamento não grava; mesmo horário não grava; listagem ordenada. `MigracaoHistoricoHorariosTest` (vazio e populado). Endpoint: 200, 401, 403, 404. Rodar no PostgreSQL do CI.

## 7. Critérios de aceite

- [ ] Todo reagendamento, direto ou por pedido, grava o horário anterior e o novo.
- [ ] A visita mantém o identificador; a consulta devolve o histórico em ordem.
- [ ] A limitação dos reagendamentos antigos está registrada.

## 8. Cuidados e fora de escopo

- Gravar o histórico dentro de `reagendarVisita`, nunca nos controllers, para nenhum caminho escapar.
- Não expor o histórico ao participante.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF24** (interface Web/Mobile; requisitos relacionados: RF12, RF18, RF19, RF23): “Permitir ao pesquisador analisar solicitações de reagendamento, aprovar um novo horário ou recusar com justificativa. O participante deve consultar a decisão no aplicativo.”

### 9.2 Critério de aceite do PBI (planejamento)

> o horário original vale enquanto o pedido está pendente; a aprovação exige participante ativo e ausência de conflito; o horário anterior fica no histórico; a recusa exige justificativa; cada pedido recebe só uma decisão; o app mostra a decisão e o horário vigente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 5 | RF24: quem decide o reagendamento passa a ser o pesquisador do estudo (hoje é o coordenador), que aprova com novo horário ou recusa com justificativa de 5 a 500 caracteres. O coordenador consulta | T185 a T189 |
| 6 | RF24: o horário anterior é guardado em um histórico de horários da visita; a visita mantém o mesmo identificador | T186, T220 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T186 · Histórico de horários e migration.** Primeiro crie a entidade HistoricoHorarioVisita com visita, horário anterior, horário novo, origem (coordenador ou pedido), solicitação, autor e data. Depois escreva a migration V8_35_1__visit_schedule_history.sql. Em seguida grave o histórico em todo reagendamento, inclusive o direto do RF12. Por fim, registre que reagendamentos anteriores à migração não têm histórico.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
