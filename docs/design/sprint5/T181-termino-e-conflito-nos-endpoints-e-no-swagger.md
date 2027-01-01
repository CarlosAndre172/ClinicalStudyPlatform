# T181 · Término e conflito nos endpoints e no Swagger

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 3h · **Prazo:** Qua 30/12  
> **Depende de:** T180  
> **Situação:** Implementada e validada localmente; revisão da PR e integração pendentes.

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Incluir a duração e o horário de término nas respostas de agenda, histórico e visitas do participante, documentar o novo código de erro no contrato e conferir o Swagger contra o YAML.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Respostas que mostram horário de visita: `VisitaAgendadaResponse`, `AgendaItemResponse`, `VisitaDoParticipanteResponse`, `MinhaVisitaResponse`, `HistoricoParticipanteResponse.VisitaDoHistorico`, e `MinhaSolicitacaoResponse`/`SolicitacaoResponse` (data atual da visita).
- `ContratoOpenApiSprint3Test` e `SwaggerSprint4Test` comparam os campos do YAML com os dos records; `ErroResponse` é o formato único de erro.
- Saída de data e hora é `OffsetDateTime` no fuso do `Clock` da aplicação.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VisitaAgendadaResponse.java` | Alterar | `duracaoMinutos`, `dataHoraTermino` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/AgendaItemResponse.java` | Alterar | idem |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VisitaDoParticipanteResponse.java` | Alterar | idem |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/MinhaVisitaResponse.java` | Alterar | idem |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/HistoricoParticipanteResponse.java` | Alterar | `VisitaDoHistorico` com duração e término |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ErroResponse.java` | Alterar | Campo opcional `detalhes` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/ApiExceptionHandler.java` | Alterar | Preenche `detalhes` a partir da exceção |
| `docs/api/openapi-sprint3.yaml` | Alterar | Campos novos e o 409 nas operações de agendamento |
| `docs/api/openapi-sprint4.yaml` | Alterar | Campos novos em `/api/me` e no atendimento; o 409 |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint3Test.java` | Alterar | Campos novos |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AgendamentoConflitoEndpointTest.java` | Criar | 409 com `detalhes` |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T181-NN`) precisam estar atendidos para a task ser concluída.

### Respostas
- **RQ-T181-01** Todas as respostas de visita agendada listadas acima trazem `duracaoMinutos` (inteiro) e `dataHoraTermino` (`OffsetDateTime`, `início + duração`, no mesmo fuso do início).
- **RQ-T181-02** `MinhaSolicitacaoResponse` e `SolicitacaoResponse` não mudam de forma: o horário atual continua em `dataHoraVisita`/`dataHoraAtual`; a duração entra só no detalhe da visita.

### Erro
- **RQ-T181-03** `ErroResponse` ganha `detalhes` (objeto livre, opcional, ausente quando vazio); `ConflitoRegraException` aceita `detalhes` e o `ApiExceptionHandler` o copia para a resposta.
- **RQ-T181-04** O 409 `CONFLITO_DE_HORARIO` documenta no YAML, nas operações de agendar, reagendar e atender, o objeto `detalhes` (`visitaAgendadaId`, `visitaNome`, `estudoTitulo`, `dataHora`, `dataHoraTermino`) e a mensagem "Conflito de horário com «{visita}» ({estudo}), de {início} a {término}."

### Conferência
- **RQ-T181-05** Conferir o Swagger UI contra os YAMLs: os campos novos, o 409 e o 400 `DURACAO_INVALIDA` aparecem nos dois, e `ContratoOpenApiSprint3Test` e `SwaggerSprint4Test` passam.
- **RQ-T181-06** Gerar de novo `schema.d.ts` na web e no app (`npm run api:tipos`) e commitar.

## 5. Contrato, regras e códigos de erro

Ajustes 11 e 23; seção 4.2 das convenções (campos novos) e seção 5 (`CONFLITO_DE_HORARIO`). O `ErroResponse.detalhes` é compatível: clientes antigos o ignoram.

## 6. Testes

`AgendamentoConflitoEndpointTest`: 409 com `codigoRegra`, `mensagem` e `detalhes` corretos em agendar, reagendar e atender. Testes de DTO: término = início + duração, inclusive na virada do dia e do horário de verão. Teste de contrato e Swagger. Regressão dos testes de endpoint que comparam o corpo inteiro. Resultados, evidências e reprodução em [testes-t181.md](../../testes/testes-t181.md).

## 7. Critérios de aceite

- [x] Agenda, histórico e visitas do participante trazem duração e término.
- [x] O código `CONFLITO_DE_HORARIO` e o objeto `detalhes` estão no YAML e no Swagger.
- [x] Os tipos gerados da web e do app estão atualizados.

## 8. Cuidados e fora de escopo

- Não criar outro formato de erro: `detalhes` é campo opcional do formato único.
- Não expor dados de outro paciente na mensagem: o conflito só mostra visitas **da mesma pessoa**.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF23** (interface Web; requisitos relacionados: RF06, RF12, RF19): “Registrar a duração das visitas e impedir agendamentos ou reagendamentos com sobreposição de horários para o mesmo participante.”

### 9.2 Critério de aceite do PBI (planejamento)

> a duração é maior que zero; o conflito considera início e término; visitas canceladas não bloqueiam; uma visita pode começar quando outra termina; a API impede agendar ou reagendar com conflito.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 3 | RF23: o conflito considera o intervalo [início, término) de todas as visitas não canceladas da mesma pessoa. Quando há conta vinculada, vale para todos os estudos em que ela participa; sem conta, vale dentro da participação | T180, T181 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T181 · Término e conflito nos endpoints e no Swagger.** Primeiro inclua duração e horário de término nas respostas de agenda, histórico e visitas do participante. Depois documente o novo código de erro no contrato. Por fim, confira o Swagger contra o YAML.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
