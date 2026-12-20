# T221 · Consultas compartilhadas com filtros

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 5h · **Prazo:** Sex 29/01  
> **Depende de:** T220  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar um único objeto de filtro (`FiltroDeAcompanhamento`) usado pelo painel e pelo relatório, aplicá-lo nas consultas existentes (RF21 e RF22) contando cada visita uma vez mesmo reagendada, acrescentar canceladas separadas das pendentes, reagendamentos e retiradas por data e criar os índices necessários (`V8_40_1`).

## 2. Contexto: o que já existe e deve ser reaproveitado

- `PainelService` calcula `candidatos`, `participantes`, `visitas` e `pedidos` com `agora`; `RelatorioService` usa `de`/`ate` do controlador. Os repositórios (`VisitaAgendadaRepository`, `CandidatoRepository`, `RetiradaParticipacaoRepository`) têm consultas agregadas separadas.
- O documento `docs/sprint5/indicadores.md` (T220) é a especificação.
- O histórico de horários (T186) permite contar visitas reagendadas por data.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/FiltroDeAcompanhamento.java` | Criar | Objeto único: `de`, `ate`, `situacoes`, `agora` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/SituacaoFiltro.java` | Criar | Seis valores |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/PainelService.java` | Alterar | Recebe o filtro |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/RelatorioService.java` | Alterar | Recebe o mesmo filtro |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ExportadorCsv.java` | Alterar | Recebe o filtro |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/VisitaAgendadaRepository.java` | Alterar | Consultas filtradas, uma visita uma vez |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/RetiradaParticipacaoRepository.java` | Alterar | Retiradas por data |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/HistoricoHorarioVisitaRepository.java` | Alterar | Visitas reagendadas por data |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/PainelEstudoResponse.java` | Alterar | `filtro`, `reagendadas`, `retiradasNoPeriodo` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/RelatorioEstudoResponse.java` | Alterar | Mesmos campos |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_40_1__report_filter_indexes.sql` | Criar | Índices por data e situação |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/FiltroDeAcompanhamentoTest.java` | Criar | Regras do filtro |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T221-NN`) precisam estar atendidos para a task ser concluída.

### Objeto de filtro único
- **RQ-T221-01** `FiltroDeAcompanhamento(LocalDate de, LocalDate ate, Set<SituacaoFiltro> situacoes, LocalDateTime agora)`: valida (período invertido e situação desconhecida são erros), converte para intervalo de `LocalDateTime` (`[de 00:00, ate+1 00:00)`) e expõe `incluiSituacao(...)`; **sem Spring**, testável.
- **RQ-T221-02** Painel e relatório recebem **o mesmo objeto**; os dois CSV também. Nenhum serviço interpreta `de`/`ate`/`situacao` por conta própria.
- **RQ-T221-03** Sem nenhum parâmetro, o resultado é **idêntico ao da Sprint 4** (compatibilidade; teste de regressão).

### Consultas
- **RQ-T221-04** Aplicar o filtro às contagens e listas de visitas e aos candidatos/participantes conforme a tabela do `docs/sprint5/indicadores.md`; **cada visita é contada uma vez**, mesmo reagendada (contar por `visita_agendada.id`, usando a data/hora atual da visita).
- **RQ-T221-05** Novos números: `visitas.canceladas` já separada de `pendentes`; `reagendadas` (visitas distintas com reagendamento no período, pelo histórico) e `retiradasNoPeriodo` (pela data da retirada); `candidatos.emEspera` fica para a T231.
- **RQ-T221-06** O filtro de situação **não** afeta o funil de recrutamento, as vagas nem os pedidos (T220).
- **RQ-T221-07** A resposta devolve o `filtro` aplicado (`de`, `ate`, `situacoes`) para a tela e a impressão repetirem.

### Índices (`V8_40_1__report_filter_indexes.sql`)
- **RQ-T221-08** Índices nas colunas consultadas: `visitas_agendadas(estudo/participacao, data_hora, situacao)`, `retiradas_participacao(data_retirada)`, `historico_horarios_visita(criado_em)`, `solicitacoes_participante(estudo, situacao, respondido_em)`, conforme o plano de execução real; `CREATE INDEX IF NOT EXISTS`-compatível com H2 e PostgreSQL.
- **RQ-T221-09** Conferir com `EXPLAIN` (PostgreSQL) que as consultas do painel e do relatório com filtro usam índice e anexar o resultado ao Pull Request.

## 5. Contrato, regras e códigos de erro

Seção 4.2 das convenções (`filtro`, `reagendadas`, `retiradasNoPeriodo`); ajuste 21; `docs/sprint5/indicadores.md`.

## 6. Testes

`FiltroDeAcompanhamentoTest` (períodos, situações, inclusividade, `agora`); serviço com cenário de cancelamento, reagendamento e retirada; regressão sem filtro. A comparação cruzada completa é da T225.

## 7. Critérios de aceite

- [ ] Painel e relatório usam o mesmo objeto de filtro e contam cada visita uma vez.
- [ ] Canceladas separadas das pendentes, reagendamentos e retiradas por data.
- [ ] Índices criados e conferidos.

## 8. Cuidados e fora de escopo

- Nenhum número novo sem estar em `indicadores.md`.
- Sem filtro, o resultado não muda: os testes da Sprint 4 continuam passando.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T221 · Consultas compartilhadas com filtros.** Primeiro crie um único objeto de filtro usado pelo painel e pelo relatório. Depois aplique-o nas consultas existentes (RF21 e RF22), contando cada visita uma vez mesmo reagendada. Em seguida acrescente canceladas separadas das pendentes, reagendamentos e retiradas por data. Por fim, crie índices para as datas e situações consultadas.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
