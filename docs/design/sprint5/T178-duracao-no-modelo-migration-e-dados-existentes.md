# T178 · Duração no modelo, migration e dados existentes

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 3h · **Prazo:** Seg 28/12  
> **Depende de:** T177  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Acrescentar a duração em minutos à visita prevista e à visita agendada, com migration, CHECK e preenchimento dos registros existentes, e fazer a visita agendada copiar a duração da prevista.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `VisitaPlanejada` (`dia_previsto`, `tolerancia`, `ordem`) e `VisitaAgendada` (`data_hora_agendada`) não têm duração. As migrations anteriores são a `V7_26_1` e a `V7_30_1`; esta é a primeira de `V8_34_*`.
- `AgendamentoVisitaService.agendarVisita` cria a `VisitaAgendada` a partir da `VisitaPlanejada`; `reagendarVisita` só troca a data. Os scripts `R__demo_*` fazem `INSERT` sem duração: o `DEFAULT 60` os mantém válidos (ajuste 10).
- `MigracaoSeguraTest` é o modelo para provar a migration em banco vazio e em banco populado.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_34_1__visit_duration.sql` | Criar | Colunas, DEFAULT 60 e CHECK |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/regra/DuracaoDeVisita.java` | Criar | Constantes `MINIMA = 1`, `MAXIMA = 1440`, `PADRAO = 60` e validação |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/VisitaPlanejada.java` | Alterar | `duracaoMinutos` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/VisitaAgendada.java` | Alterar | `duracaoMinutos` e `dataHoraTermino()` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AgendamentoVisitaService.java` | Alterar | Copia a duração da visita prevista |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VisitaResponse.java` | Alterar | `duracaoMinutos` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/MigracaoDuracaoTest.java` | Criar | Banco vazio e banco populado |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AgendamentoVisitaServiceTest.java` | Alterar | Cópia da duração |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T178-NN`) precisam estar atendidos para a task ser concluída.

### Migration `V8_34_1__visit_duration.sql`
- **RQ-T178-01** `ALTER TABLE visitas_planejadas ADD COLUMN IF NOT EXISTS duracao_minutos INTEGER NOT NULL DEFAULT 60` e o mesmo em `visitas_agendadas`: todo registro existente recebe **60 minutos** (regra 2).
- **RQ-T178-02** `CHECK (duracao_minutos BETWEEN 1 AND 1440)` nas duas tabelas (nomes `chk_visitas_duracao` e `chk_visitas_agendadas_duracao`). O `DEFAULT` **não** é removido (ajuste 10).
- **RQ-T178-03** Sem `ON DELETE CASCADE`, sem apagar nem reescrever dados; compatível com H2 (modo PostgreSQL) e PostgreSQL.

### Entidades e regra
- **RQ-T178-04** `DuracaoDeVisita` (classe final, sem Spring) concentra `MINIMA`, `MAXIMA`, `PADRAO` e `valida(Integer)`, que lança `ValidacaoRegraException("DURACAO_INVALIDA", ...)`; a T179 e o domínio usam a mesma regra.
- **RQ-T178-05** `VisitaPlanejada.duracaoMinutos` e `VisitaAgendada.duracaoMinutos` (`int`, `@Column(nullable = false)`), com valor inicial `DuracaoDeVisita.PADRAO`.
- **RQ-T178-06** `VisitaAgendada.dataHoraTermino()` devolve `dataHoraAgendada.plusMinutes(duracaoMinutos)`; o término **não** é uma coluna (ajuste 11).
- **RQ-T178-07** `agendarVisita` copia `visitaPlanejada.getDuracaoMinutos()` para a `VisitaAgendada`; `reagendarVisita` **mantém** a duração da visita agendada, mesmo que a prevista tenha mudado.
- **RQ-T178-08** `VisitaResponse` (visita prevista) passa a trazer `duracaoMinutos`; os demais DTOs de agenda ficam para a T181.

### Validação da migração
- **RQ-T178-09** Em banco populado pela Sprint 4 (perfil `demo`): nenhuma linha com duração nula, **todas** com 60, e o `CHECK` recusa 0 e 1441 nas duas tabelas.
- **RQ-T178-10** Registrar no Pull Request a contagem de linhas por tabela antes e depois.

## 5. Contrato, regras e códigos de erro

Seção 6 das convenções (`V8_34_1`) e ajustes 10 e 11. O campo entra na entrada da visita prevista na T179 e nas respostas de agenda na T181.

## 6. Testes

`MigracaoDuracaoTest`: banco vazio; banco populado até a `V7_30_1` (duração 60 em visitas previstas e agendadas); `CHECK` com 0 e 1441. `AgendamentoVisitaServiceTest`: a visita agendada copia a duração e o reagendamento a preserva. Teste unitário de `DuracaoDeVisita`. Rodar no PostgreSQL do CI.

## 7. Critérios de aceite

- [ ] A migration roda em banco vazio e populado, e todos os registros existentes ficam com 60 minutos.
- [ ] O agendamento copia a duração e o reagendamento a preserva.
- [ ] Os scripts de demonstração das Sprints anteriores continuam carregando.

## 8. Cuidados e fora de escopo

- O teto de 1440 limita a janela de busca do conflito (T180): se mudar, mude lá também.
- Não criar coluna de término.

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

> **T178 · Duração no modelo, migration e dados existentes.** Primeiro acrescente a duração em minutos à visita prevista e à visita agendada. Depois escreva a migration V8_34_1__visit_duration.sql com o CHECK de valor maior que zero e o preenchimento dos registros existentes (regra 2). Em seguida ajuste as entidades e os DTOs. Por fim, valide a migração em banco populado.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
