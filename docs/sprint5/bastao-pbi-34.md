# Passagem de bastão — PBI-34 para PBI-35

**Projeto:** ClinicalStudyPB
**Release:** Release 3 (Sprint 5)
**Origem:** I3 — PBI-34, RF23 (T178 a T184)
**Destino:** I7 — PBI-35, RF24
**Data:** 30/12/2026

## 1. O que o PBI-34 entrega

- Duração obrigatória de 1 a 1440 minutos, com padrão de 60 minutos para dados anteriores.
- Término calculado pelo início mais a duração. Intervalos com início inclusivo e término exclusivo: visitas consecutivas são permitidas.
- Conflito para a mesma pessoa, inclusive entre estudos quando há conta vinculada. Visitas canceladas e a própria visita no reagendamento não bloqueiam.
- Validação no backend, apresentação da duração e do término nas interfaces e tratamento do conflito.

## 2. Integração com a aprovação do RF24

Reutilizar `service/ConflitoDeHorarioService.java`, método `verificar(UUID participacaoId, LocalDateTime inicio, int duracao, UUID ignorarVisitaId)`. Na aprovação de reagendamento, informar o ID da visita reagendada para ignorá-la na comparação.

A verificação deve ocorrer dentro da transação de escrita, após os bloqueios e as validações do RF12, antes de persistir a mudança. Preservar a ordem de aquisição dos bloqueios: **conta → participação → visita → solicitação**. Não substituir a verificação transacional por uma consulta prévia da interface.

Preservar as duas camadas de autorização do RF31 e a operação `DECIDIR_REAGENDAMENTO`, conforme a [matriz de permissões](matriz-de-permissoes.md).

## 3. Contrato de erro

- HTTP 400, `DURACAO_INVALIDA`: duração fora dos limites.
- HTTP 409, `CONFLITO_DE_HORARIO`: sobreposição de horários.
- Quando o autor pode ler o estudo conflitante, `detalhes` contém `visitaAgendadaId`, `visitaNome`, `estudoTitulo`, `dataHora` e `dataHoraTermino`.
- Sem permissão de leitura, o conflito continua bloqueando a operação, mas a mensagem é genérica e não expõe os dados do outro estudo. A interface deve aceitar a ausência de `detalhes`.

## 4. Referências e demonstração

| O quê | Onde |
|---|---|
| Regra de duração | `domain/regra/DuracaoDeVisita.java` |
| Regra de sobreposição | `domain/regra/RegraConflitoDeHorario.java` |
| Serviço compartilhado | `service/ConflitoDeHorarioService.java` |
| E2E web | `web/ClinicalStudyPB/e2e/tests/duracao-conflito.spec.ts` |
| Dados demo | `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_34_duracao_conflito.sql` |
| Testes demo | `DemoDuracaoConflitoTest` e `DemoDataIntegrationTest` |

No estudo **Demo - Duração e conflito**, CAND-001 tem visita das 10h às 11h; CAND-002 tem visita cancelada; CAND-003 usa a conta fictícia `demo.doispapeis@clinicalstudy.test`, também participante do estudo B, com visita às 10h30 nesse outro estudo. Consultar as datas efetivas na agenda.

## 5. Evidências e validação local

- Playwright: `npm run test:e2e -- duracao-conflito --repeat-each=3 --workers=1` — três repetições aprovadas, além de dois testes de preparação.
- Backend: `mvnw.cmd -B -Dtest=DemoDuracaoConflitoTest,DemoDataIntegrationTest test` — testes aprovados.
- PostgreSQL: migration aplicada sobre dados existentes; reexecução do SQL em transação com rollback, sem novas inserções.
- Capturas: [duração](../imagens/sprint5/rf23-duracao.png), [conflito](../imagens/sprint5/rf23-conflito.png) e [horário livre](../imagens/sprint5/rf23-horario-livre.png).

Os dados demo de cancelamento e conflito entre estudos foram conferidos no banco; essa conferência não substitui testes funcionais.

## 6. Resultado final da regressão local

| Validação | Resultado |
|---|---|
| Backend — Maven clean verify | 2.103 testes aprovados |
| Backend — JaCoCo | Todos os limites atendidos |
| Web — Build e lint | Aprovados |
| Web — Vitest | 567 testes aprovados |
| Web — Playwright | 56 testes aprovados |
| Mobile — TypeScript | Aprovado |
| Mobile — Lint | Zero erros e um aviso em arquivo gerado pelo Expo |
| Mobile — Jest | 424 testes aprovados |
| **Total** | **3.150 testes aprovados** |

Durante a regressão, foram adequados os testes dos dados demo de solicitações e o cenário E2E de desfecho de visitas (RF13), preservando as regras de negócio e as verificações originais.

O cenário RF13 foi aprovado na regressão completa, mas não foi validado especificamente durante a madrugada.

A regressão local foi concluída com sucesso. A validação da CI remota permanece pendente até a publicação da branch e a abertura da Pull Request.

## 7. Ajustes após revisão técnica

- Cenário E2E do RF23 marcado com `@smoke` e `@regressao`, garantindo sua seleção nos dois fluxos de testes.
- Seleção pelo smoke confirmada e três repetições do cenário E2E aprovadas.
- Testes dos dados demo reforçados para verificar o vínculo, a duração, o horário e a situação da visita conflitante no outro estudo.
- Regressão direcionada dos dados demo: 25 testes aprovados, sem falhas.
- README atualizado com os novos vínculos e agendamentos da conta de demonstração.

### Cuidados com os dados de demonstração

Em bancos populados em datas diferentes, as janelas de agendamento dos estudos podem não coincidir. Para demonstrar o conflito entre estudos, conferir previamente as datas efetivas e as janelas do RF12.

Recomenda-se utilizar uma carga recente em ambiente exclusivo de demonstração, preservando os bancos existentes.

A validação das janelas foi realizada em uma carga nova. A execução na CI remota permanece pendente.
