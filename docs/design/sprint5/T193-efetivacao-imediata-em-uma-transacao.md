# T193 · Efetivação imediata em uma transação

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 5h · **Prazo:** Seg 11/01  
> **Depende de:** T192  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Fazer a confirmação do participante efetivar a retirada na hora, em uma só transação: reaproveitar o serviço de retirada do RF16, cancelar as visitas futuras pendentes, encerrar os pedidos de reagendamento e registrar tudo, bloqueando novas operações da participação.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `SolicitacaoParticipanteService.pedirRetirada` (Sprint 4) cria o pedido `PENDENTE`; `RetiradaService.registrar(participacaoId, ComandoRetirada(motivo, solicitante, dataRetirada), usuarioId)` (Sprint 3, T102) retira, cancela as visitas futuras e fecha pedidos; `AtendimentoSolicitacaoService.efetivarRetirada` o chama para o coordenador.
- `RetiradaService` exige motivo de 5 caracteres (`MOTIVO_OBRIGATORIO`); `retiradas_participacao.motivo` é `NOT NULL`, e `solicitante` aceita `PARTICIPANTE`.
- Já existem bloqueios `PARTICIPANTE_RETIRADO` em agendamento, desfecho, resultado e pedidos; `FechamentoDeSolicitacoes.recusarReagendamentosDaParticipacao` usa a resposta "participante retirado".
- A vaga continua ocupada (regra 8, ajuste 17): `ParticipacaoService.incluir` conta todas as participações.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/SolicitacaoParticipanteService.java` | Alterar | `pedirRetirada` passa a efetivar |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/RetiradaService.java` | Alterar | Motivo opcional só para `PARTICIPANTE` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/MeController.java` | Alterar | Resposta `MinhaRetiradaResponse` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/MinhaRetiradaResponse.java` | Alterar | Mapeamento |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/SolicitacaoParticipanteRepository.java` | Alterar | Pedido de retirada pendente da participação, com bloqueio |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_36_1__voluntary_withdrawal.sql` | Criar (só se preciso) | Conclusão deste design: **não é necessária** |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/SolicitacaoParticipanteServiceTest.java` | Alterar | Efetivação |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RetiradaServiceTest.java` | Alterar | Motivo opcional do participante |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T193-NN`) precisam estar atendidos para a task ser concluída.

### Efetivação em uma transação
- **RQ-T193-01** `pedirRetirada` valida na ordem 404 → `ESTUDO_ENCERRADO` → `PARTICIPANTE_JA_RETIRADO` → `CIENCIA_OBRIGATORIA`, bloqueia a participação (projeção antes do bloqueio) e chama `RetiradaService.registrar` com solicitante `PARTICIPANTE`, **data de hoje** (fuso do `Clock`) e o motivo informado.
- **RQ-T193-02** Sem motivo (nulo ou em branco), grava "Retirada voluntária confirmada pelo participante no aplicativo." Só para `PARTICIPANTE`: a retirada direta do coordenador e a efetivação legada continuam exigindo 5 caracteres (ajuste 16).
- **RQ-T193-03** `registrado_por_id` é a **conta do participante**; a retirada fica com `solicitante = PARTICIPANTE`.
- **RQ-T193-04** As **visitas futuras pendentes** (`AGENDADA` com data futura) são canceladas, os **pedidos de reagendamento pendentes** são encerrados (`RECUSADA`, "participante retirado") e a participação vira `RETIRADO`, **tudo ou nada**.

### Registro do pedido
- **RQ-T193-05** Se a participação tem um pedido de retirada `PENDENTE` (legado, T192), é **ele** que passa a `ATENDIDA` (respondido pela conta do participante, resposta "Retirada efetivada pelo participante."); senão, nasce um pedido `RETIRADA` já `ATENDIDA` (mesmos campos), para a trilha e as contagens do painel e do relatório da Sprint 4.

### Bloqueios depois da retirada
- **RQ-T193-06** Conferir por teste que, para a participação `RETIRADO`, ficam bloqueados: **agendar**, **reagendar**, **registrar desfecho** e **salvar resultado** de visitas futuras (`PARTICIPANTE_RETIRADO`), e que visitas e resultados **anteriores** continuam consultáveis.

### Migration
- **RQ-T193-07** A `V8_36_1__voluntary_withdrawal.sql` só é criada se algum CHECK ou `NOT NULL` recusar o dado; com o texto padrão de motivo e a conta do participante como responsável pelo registro, as colunas atuais aceitam (ajuste 2). Registrar no Pull Request a verificação feita.

## 5. Contrato, regras e códigos de erro

Operação 8 alterada na T192; ajustes 2, 15, 16 e 17; regras 7 e 8 do planejamento.

## 6. Testes

Serviço: efetivação completa (retirada, visitas canceladas, pedidos encerrados, pedido registrado como `ATENDIDA`), motivo opcional, reaproveitamento do pedido legado. A transação real, a repetição e a concorrência são da T197.

## 7. Critérios de aceite

- [ ] A confirmação efetiva a retirada sem aprovação, com a data de hoje.
- [ ] Visitas futuras pendentes canceladas e pedidos de reagendamento encerrados na mesma transação.
- [ ] Novos agendamentos e registros em visitas futuras ficam bloqueados; o histórico permanece.

## 8. Cuidados e fora de escopo

- Não duplicar a lógica da retirada: o RF16 é a fonte.
- Não liberar a vaga (regra 8).
- O participante **não** passa a poder desfazer a retirada: `RETIRADO` é irreversível.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF25** (interface Web/Mobile; requisitos relacionados: RF13, RF15, RF16, RF20): “Efetivar a retirada voluntária solicitada pelo participante, registrando a data e cancelando automaticamente suas visitas futuras pendentes.”

### 9.2 Critério de aceite do PBI (planejamento)

> a confirmação efetiva a retirada sem aprovação; a data é automática; visitas futuras pendentes são canceladas; pedidos de reagendamento pendentes são encerrados; novos agendamentos ficam bloqueados; visitas anteriores e resultados continuam no histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 7 | RF25: a confirmação do participante no app efetiva a retirada na hora (hoje o coordenador efetiva). O motivo é opcional. Pedidos de retirada que estiverem pendentes na migração continuam visíveis para o coordenador efetivar | T192 a T196 |
| 8 | RF25 e RF29: a vaga do participante retirado continua ocupada, como na Sprint 3. Assim, uma vaga só surge se o limite do estudo aumentar. Se o PO quiser que a retirada libere a vaga, o RF29 e o painel mudam | T193, T228 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T193 · Efetivação imediata em uma transação.** Primeiro reaproveite o serviço de retirada (RF16) com solicitante PARTICIPANTE, data de hoje e motivo opcional. Depois escreva a migration V8_36_1__voluntary_withdrawal.sql, se o motivo ou o responsável pelo registro precisarem aceitar outros valores. Em seguida cancele as visitas futuras pendentes, encerre os pedidos de reagendamento e registre tudo na mesma transação. Por fim, garanta que agendar, reagendar, registrar desfecho e salvar resultado de visitas futuras fiquem bloqueados para essa participação.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
