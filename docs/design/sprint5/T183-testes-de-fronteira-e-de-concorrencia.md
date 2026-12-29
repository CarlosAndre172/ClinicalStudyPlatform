# T183 · Testes de fronteira e de concorrência

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 4h · **Prazo:** Qui 31/12  
> **Depende de:** T180, T182  
> **Situação:** Implementada e validada localmente e no CI do commit `a115886`; revisão da PR e integração pendentes.

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir a regra de conflito com testes de fronteira, de conflito entre estudos, de reagendamento da própria visita e de concorrência com PostgreSQL, mais os testes de componente da mensagem.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AgendamentoConcorrenciaTest` e `DisparoSimultaneo` (disparo simultâneo, sem `@Transactional`, limpeza no `@AfterEach`); `CenarioSolicitacao` foi reaproveitado e estendido para montar participações com ou sem conta e visitas previstas com duração; `CenarioRecrutamento` auxilia a criação dos agendamentos pela API.
- O job `Backend (testes no PostgreSQL)` é o que prova o bloqueio real.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RegraConflitoDeHorarioTest.java` | Alterar | Matriz de fronteiras |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ConflitoDeHorarioServiceTest.java` | Alterar | Ignorar a própria visita no reagendamento sem ignorar outra sobreposição |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AgendamentoConflitoEndpointTest.java` | Alterar | Todos os status |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AgendamentoConflitoConcorrenciaTest.java` | Criar | Concorrência no PostgreSQL |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/support/CenarioSolicitacao.java` | Alterar | Duração, participações com ou sem conta e conta entre estudos |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AgendamentoParticipantePage.test.tsx` | Alterar | Mensagem do 409 |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/FormularioDataHora.test.tsx` | Criar | Valores mantidos no erro |
| `mobile/ClinicalStudyPB/src/telas/__tests__/detalhe-visita-acoes.test.tsx` | Alterar | Término no detalhe nos limites de duração |
| `docs/testes/testes-t183.md` | Criar | Evidências, comandos e rastreabilidade dos requisitos |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T183-NN`) precisam estar atendidos para a task ser concluída.

### Fronteiras
- **RQ-T183-01** Começar **exatamente** no término da outra visita é aceito (201); começar **um minuto antes** é recusado (409); terminar exatamente no início da outra é aceito.
- **RQ-T183-02** Visita `CANCELADA` não bloqueia; `REALIZADA` e `AUSENTE` bloqueiam o horário que ocuparam.
- **RQ-T183-03** Contida, que contém e idêntica à outra: 409.

### Entre estudos e reagendamento
- **RQ-T183-04** Com a **mesma conta** vinculada em dois estudos, o conflito vale entre eles e a mensagem traz o estudo da visita em conflito; **sem conta**, duas participações diferentes (dois candidatos) não conflitam.
- **RQ-T183-05** Reagendar uma visita para um horário que se sobrepõe **à própria visita antes da mudança** é aceito (a visita é ignorada).
- **RQ-T183-06** Aprovar um pedido (`atender`) com conflito dá 409 e o pedido segue `PENDENTE`.

### Concorrência (PostgreSQL)
- **RQ-T183-07** Duas requisições simultâneas para horários sobrepostos da mesma participação: um 201 e um 409; depois do teste, **nenhum par de visitas se sobrepõe** (consulta ao banco).
- **RQ-T183-08** O mesmo, com a mesma conta em **dois estudos** (o caso que exige o bloqueio da conta).
- **RQ-T183-09** Agendar e reagendar ao mesmo tempo para o mesmo horário: sem 500, sem sobreposição e sem deadlock (repetir 50 vezes).

### Componentes
- **RQ-T183-10** Web: mensagem do 409 no diálogo (visita e estudo citados), valores mantidos e foco; app: término no detalhe.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções: `CONFLITO_DE_HORARIO` e a ordem de bloqueio.

## 6. Testes

Os itens acima; `./mvnw verify` (incluindo o perfil PostgreSQL do CI) e `npm test` na web e no app. Registrar a cobertura de `RegraConflitoDeHorario` e `ConflitoDeHorarioService`.

## 7. Critérios de aceite

- [x] Fronteiras, conflito entre estudos e reagendamento cobertos.
- [x] A concorrência prova que nenhum horário sobreposto é gravado nas disputas testadas.

Os resultados dos 10 requisitos, as coberturas e as instruções de reprodução estão em [testes-t183.md](../../testes/testes-t183.md). A aprovação técnica dos cenários não substitui a revisão da PR por outro integrante nem a integração prévia da T182.

## 8. Cuidados e fora de escopo

- Testes de concorrência sem `@Transactional` e com limpeza completa; dados únicos por teste.
- Escrever junto com o código da T180 a T182, não depois.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF23** (interface Web; requisitos relacionados: RF06, RF12, RF19): “Registrar a duração das visitas e impedir agendamentos ou reagendamentos com sobreposição de horários para o mesmo participante.”

### 9.2 Critério de aceite do PBI (planejamento)

> a duração é maior que zero; o conflito considera início e término; visitas canceladas não bloqueiam; uma visita pode começar quando outra termina; a API impede agendar ou reagendar com conflito.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T183 · Testes de fronteira e de concorrência.** Escreva os testes junto com o código. Primeiro teste as fronteiras: começar exatamente no término é aceito; um minuto antes é recusado; visita cancelada não bloqueia. Depois teste o conflito entre estudos da mesma conta e o reagendamento da própria visita. Por fim, escreva o teste de concorrência com PostgreSQL e os testes de componente da mensagem.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
