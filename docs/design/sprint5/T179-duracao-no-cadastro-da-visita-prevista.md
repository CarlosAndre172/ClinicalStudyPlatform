# T179 · Duração no cadastro da visita prevista

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 2h · **Prazo:** Seg 28/12  
> **Depende de:** T178  
> **Situação:** Implementada e validada localmente; revisão da PR e integração pendentes.

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Acrescentar a duração ao contrato e ao formulário da aba Visitas, com validação no campo e na API, mostrar a duração na lista e manter a regra de editar só em planejamento.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `VisitaRequest` (`nome`, `diaPrevisto`, `tolerancia`), `VisitaService.criar/atualizar` e `AbaVisitas.tsx` (formulário de visita prevista do RF06). O estado do estudo é conferido por `EstudoAcesso.exigirPlanejamento` (`ESTUDO_FORA_DE_PLANEJAMENTO`).
- `DuracaoDeVisita` (T178) é a regra única do intervalo.
- Hoje os testes criam visitas sem duração (`CenarioRecrutamento.estudoParaAgendamento`, `ApiE2E.criarVisita`): precisam passar a enviá-la (60 por padrão nos helpers).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VisitaRequest.java` | Alterar | `duracaoMinutos` (obrigatório) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/VisitaService.java` | Alterar | Valida e grava a duração |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VisitaServiceTest.java` | Alterar | Duração |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VisitaEndpointTest.java` | Alterar | 400 `DURACAO_INVALIDA` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/support/CenarioRecrutamento.java` | Alterar | Helper com duração padrão de 60 |
| `docs/api/openapi-sprint2.yaml` | Alterar | `VisitaRequest` e `VisitaResponse` com `duracaoMinutos` |
| `web/ClinicalStudyPB/src/api/schema.d.ts` e `mobile/ClinicalStudyPB/src/api/schema.d.ts` | Regenerar | Tipos de visita a partir do contrato da Sprint 2 |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaVisitas.tsx` | Alterar | Campo "Duração (minutos)" e indicação no cartão da lista |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaVisitas.test.tsx` | Alterar | Campo, erro e lista |
| `web/ClinicalStudyPB/e2e/support/api.ts` | Alterar | `criarVisita` com `duracaoMinutos` |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T179-NN`) precisam estar atendidos para a task ser concluída.

### API
- **RQ-T179-01** `VisitaRequest.duracaoMinutos` (`Integer`) é obrigatório no contrato. Ausente, menor que 1 ou maior que 1440: **400** `DURACAO_INVALIDA` com a mensagem "A duração deve ser de 1 a 1440 minutos." (a regra é de `DuracaoDeVisita`; o código é o mesmo no campo e na API).
- **RQ-T179-02** `VisitaService.criar` e `atualizar` gravam a duração; a edição continua permitida **só em planejamento** (`ESTUDO_FORA_DE_PLANEJAMENTO`, 409). Mudar a duração não altera visitas agendadas já existentes (não há nenhuma em planejamento).
- **RQ-T179-03** `VisitaResponse` traz `duracaoMinutos`; o `openapi-sprint2.yaml` descreve o campo e o 400.

### Formulário e lista (web)
- **RQ-T179-04** Campo numérico "Duração (minutos)" no formulário da visita prevista, com valor inicial 60, `min=1`, `max=1440`, e validação no campo (mensagem antes do envio e a mesma mensagem quando a API devolver `DURACAO_INVALIDA`).
- **RQ-T179-05** A lista de visitas previstas ganha a indicação "Duração" no resumo de cada cartão existente ("60 min"; a partir de 120, "2 h", com os minutos restantes quando necessário), e a edição de uma visita já existente carrega o valor atual.
- **RQ-T179-06** Estudo fora de planejamento: o formulário continua somente leitura, como hoje (conferir que nada se tornou editável).

### Testes de apoio
- **RQ-T179-07** Os helpers de backend e do E2E passam a enviar a duração, para as suítes das Sprints anteriores continuarem verdes.

## 5. Contrato, regras e códigos de erro

Operações existentes `POST /api/estudos/{estudoId}/visitas` e `PUT .../visitas/{id}`; erro `DURACAO_INVALIDA` (seção 5 das convenções); ajuste 10.

## 6. Testes

Backend: criar e atualizar com 1, 60 e 1440 (aceitos), 0, 1441 e ausente (400); estudo fora de planejamento (409); duração na resposta. Web: campo, valor inicial, erro no campo, duração no cartão da lista e somente leitura fora de planejamento. Regressão das suítes que criam visitas. Resultados e reprodução em [testes-t179.md](../../testes/testes-t179.md).

## 7. Critérios de aceite

- [x] A visita prevista é criada e editada com duração; valores inválidos são recusados no campo e na API.
- [x] A lista mostra a duração e a regra de só editar em planejamento continua valendo.

## 8. Cuidados e fora de escopo

- A duração é obrigatória: não aceitar "vazio vira 60" na API (o `DEFAULT` é só do banco).
- Não validar no front além de `min` e `max` e da mensagem: a regra é da API.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF23** (interface Web; requisitos relacionados: RF06, RF12, RF19): “Registrar a duração das visitas e impedir agendamentos ou reagendamentos com sobreposição de horários para o mesmo participante.”

### 9.2 Critério de aceite do PBI (planejamento)

> a duração é maior que zero; o conflito considera início e término; visitas canceladas não bloqueiam; uma visita pode começar quando outra termina; a API impede agendar ou reagendar com conflito.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 2 | RF23: a duração, em minutos e maior que zero, é definida na visita prevista e copiada para a visita agendada. Os dados existentes recebem 60 minutos | T178, T179 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T179 · Duração no cadastro da visita prevista.** Primeiro acrescente o campo de duração ao contrato e ao formulário da aba Visitas (RF06), com validação no campo e na API (DURACAO_INVALIDA). Depois mostre a duração na lista de visitas previstas. Por fim, confirme que a regra de só editar em planejamento continua valendo.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
