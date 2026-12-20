# T180 · Regra de conflito de horários

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 5h · **Prazo:** Ter 29/12  
> **Depende de:** T178  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever a regra de domínio que compara intervalos `[início, término)`, aplicá-la no agendamento, no reagendamento e no atendimento de pedidos (409 `CONFLITO_DE_HORARIO` com a visita que conflita) e garantir que duas requisições simultâneas não gravem horários sobrepostos.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AgendamentoService.agendar/reagendar` aplicam as regras do RF12 (`AgendamentoVisitaService`: janela, passado, estado do estudo) e hoje bloqueiam **a participação** primeiro. `AtendimentoSolicitacaoService.atender` reagenda por `AgendamentoService.reagendar`, então a regra nova vale também para ele.
- A conta do participante liga os estudos: `Participacao → Candidato → Usuario`. Sem conta vinculada, vale só dentro da participação (regra 3).
- A ordem de bloqueio da Sprint 4 (participação → visita → solicitação) passa a ter a **conta** no início (ajuste 12). `DisparoSimultaneo` e `AgendamentoConcorrenciaTest` são os modelos de teste.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/regra/RegraConflitoDeHorario.java` | Criar | Regra pura: intervalos e primeiro conflito |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ConflitoDeHorarioService.java` | Criar | Busca as visitas da pessoa e aplica a regra |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/VisitaAgendadaRepository.java` | Alterar | `daPessoaNoPeriodo` (por conta ou por participação) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/UsuarioRepository.java` | Alterar | `buscarComBloqueio(id)` (`PESSIMISTIC_WRITE`) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AgendamentoService.java` | Alterar | Bloqueio conta → participação e verificação do conflito |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AgendamentoVisitaService.java` | Alterar | Chama a verificação depois das regras do RF12 |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ConflitoRegraException.java` | Alterar | Construtor com `detalhes` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RegraConflitoDeHorarioTest.java` | Criar | Regra pura |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ConflitoDeHorarioServiceTest.java` | Criar | Serviço com `Clock` fixo |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T180-NN`) precisam estar atendidos para a task ser concluída.

### Regra de domínio
- **RQ-T180-01** `RegraConflitoDeHorario` (sem Spring) trabalha com `Intervalo(inicio, termino)`, onde `termino = inicio + duração`. Dois intervalos conflitam quando `a.inicio < b.termino` **e** `b.inicio < a.termino`: **terminar às 10:00 e começar às 10:00 não conflita; começar às 09:59 conflita**.
- **RQ-T180-02** `primeiroConflito(novo, existentes, ignorarVisitaId)` devolve o primeiro intervalo que conflita, **ignorando a própria visita** no reagendamento, e as visitas `CANCELADA`. Realizadas e ausentes continuam ocupando o horário.

### Busca das visitas da pessoa
- **RQ-T180-03** `VisitaAgendadaRepository.daPessoaNoPeriodo`: com conta vinculada, as visitas de **todas as participações da conta** (todos os estudos, regra 3); sem conta, só as da participação. Traz as não canceladas que começam entre `novoInício − 1440 min` e `novoTérmino` (o teto da duração, ajuste 11), já com `visitaPlanejada` e `estudo` para a mensagem (`join fetch`, sem `N+1`).
- **RQ-T180-04** A regra de domínio roda sobre esse conjunto no `ConflitoDeHorarioService.verificar(participacaoId, inicio, duracao, ignorarVisitaId)`.

### Onde a regra se aplica
- **RQ-T180-05** **Agendamento (RF12)** e **reagendamento**: depois de todas as regras do RF12 (janela, passado, estado do estudo, participação ativa), a verificação é a **última** (ordem da seção 5 das convenções).
- **RQ-T180-06** **Atendimento de pedidos (RF19/RF24)**: passa pelo `AgendamentoService.reagendar` e herda a verificação; nenhum caminho que grava `dataHoraAgendada` fica sem ela.
- **RQ-T180-07** O 409 `CONFLITO_DE_HORARIO` leva `detalhes` com `visitaAgendadaId`, `visitaNome`, `estudoTitulo`, `dataHora` e `dataHoraTermino` da visita que conflita (ajuste 23).

### Concorrência
- **RQ-T180-08** Ordem de bloqueio **conta → participação → visita** (seção 5 das convenções): obter por projeção os ids da participação e da conta, bloquear a conta (`UsuarioRepository.buscarComBloqueio`, só quando existe), depois a participação, e só então ler o estado e verificar o conflito.
- **RQ-T180-09** Duas requisições simultâneas para horários sobrepostos da mesma pessoa, **em estudos diferentes**, dão um sucesso e um 409 `CONFLITO_DE_HORARIO`; nenhuma grava sobreposição.
- **RQ-T180-10** Não criar restrição de banco para o conflito (o intervalo depende da duração); o bloqueio é a garantia.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções (`CONFLITO_DE_HORARIO`, ordem de verificação, concorrência) e ajustes 11, 12 e 23. A exposição nos endpoints e no YAML é a T181.

## 6. Testes

`RegraConflitoDeHorarioTest`: fronteiras (fim igual ao início, um minuto antes, contido, contém, idêntico), ignorar a própria visita, ignorar cancelada. `ConflitoDeHorarioServiceTest`: conta com visitas em dois estudos, sem conta, só participação. Os testes de endpoint e de concorrência com PostgreSQL são da T183.

## 7. Critérios de aceite

- [ ] Agendar e reagendar com sobreposição dá 409 com a visita em conflito; fim igual ao início é aceito.
- [ ] Canceladas não bloqueiam; vale entre estudos quando há conta vinculada.
- [ ] Duas requisições simultâneas nunca gravam horários sobrepostos.

## 8. Cuidados e fora de escopo

- Verificar o conflito **depois** das regras da janela e do passado, para a mensagem mais útil vir primeiro.
- Bloquear a conta só nos fluxos que gravam horário; os demais continuam bloqueando a participação, sem risco de ciclo.
- Não carregar a entidade antes do bloqueio (lição da Sprint 4).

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
| 4 | RF23 e RF24: a janela da visita prevista (RF12) continua valendo no agendamento, no reagendamento e na aprovação | T180, T187 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T180 · Regra de conflito de horários.** Primeiro escreva a regra de domínio que compara intervalos [início, término), ignorando canceladas e a própria visita no reagendamento. Depois busque as visitas da mesma pessoa conforme a regra 3. Em seguida aplique a regra no agendamento (RF12), no reagendamento e no atendimento de pedidos (RF19), devolvendo 409 CONFLITO_DE_HORARIO com a visita que conflita. Por fim, garanta que duas requisições simultâneas não gravem horários sobrepostos, bloqueando a pessoa ou a participação na transação.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
