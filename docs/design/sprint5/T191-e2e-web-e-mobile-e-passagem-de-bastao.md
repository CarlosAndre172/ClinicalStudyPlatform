# T191 · E2E Web e Mobile e passagem de bastão

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 2h · **Prazo:** Sex 08/01  
> **Depende de:** T190  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o fluxo completo (o participante pede no app, o pesquisador aprova um e recusa outro na web, e o app mostra as decisões), atualizar a demonstração e as capturas e passar o bastão a I5 com o histórico de horários pronto para o painel.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Playwright já tem `solicitacoes-reagendamento.spec.ts` (Sprint 4, coordenador decide): é reescrito para o pesquisador. `.maestro/fluxo-solicitacoes.yaml` cobre o pedido no app.
- O E2E web não tem sessão de participante: o pedido e a conferência do participante são pela API (como na Sprint 4); o Maestro cobre o app.
- `R__demo_26_solicitacoes.sql` já cria pedidos pendentes no estudo `2601`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/decisao-reagendamento.spec.ts` | Criar | Aprova um e recusa outro |
| `web/ClinicalStudyPB/e2e/tests/solicitacoes-reagendamento.spec.ts` | Alterar | Decisor passa a ser o pesquisador |
| `web/ClinicalStudyPB/e2e/pages/SolicitacoesPage.ts` | Alterar | Conflito e histórico |
| `web/ClinicalStudyPB/e2e/support/api.ts` | Alterar | `pesquisadorDoEstudo`, `pedirReagendamento` |
| `mobile/ClinicalStudyPB/.maestro/fluxo-decisao.yaml` | Criar | Pede, aguarda e confere a decisão no app |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_35_decisao_reagendamento.sql` | Criar | Pedidos para decidir e histórico |
| `docs/imagens/sprint5/` | Alterar | `rf24-solicitacoes`, `rf24-aprovacao`, `rf24-recusa`, `rf24-historico`, `rf24-app-decisao` |
| `README.md` | Alterar | RF24 na web e no app |
| `docs/sprint5/bastao-pbi-35.md` | Criar | Nota para I5 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T191-NN`) precisam estar atendidos para a task ser concluída.

### E2E web e mobile
- **RQ-T191-01** Playwright: o participante (pela API) cria dois pedidos; o **pesquisador do estudo** aprova um (com data livre) e recusa o outro (com justificativa); conferir pela API (`GET /api/me/pedidos`) a decisão, a resposta e o horário vigente.
- **RQ-T191-02** Cenário de erro: aprovar em horário com conflito mostra a mensagem e deixa o pedido pendente; o **coordenador** abre a aba e não vê botões de decisão.
- **RQ-T191-03** Maestro `fluxo-decisao.yaml`: o participante pede no app; (depois da decisão feita pela API do script) o app mostra "Aprovado" com o novo horário e "Recusado" com a justificativa; capturas.

### Demonstração
- **RQ-T191-04** `R__demo_35_decisao_reagendamento.sql` (repetível): dois pedidos pendentes no estudo `2601`, a visita já aprovada com uma linha de histórico, e a visita com conflito para o cenário de erro; conferido por teste.

### Entrega
- **RQ-T191-05** Capturas copiadas para `docs/imagens/sprint5/`; README com o RF24 (regras, erros, capturas); RF24 marcado como concluído.
- **RQ-T191-06** Nota `docs/sprint5/bastao-pbi-35.md` para **I5**: o histórico de horários está pronto para o painel (tabela `historico_horarios_visita`, `HistoricoHorarioService`, origem `COORDENADOR`/`PEDIDO`) e a aprovação reaproveita `ConflitoDeHorarioService`.
- **RQ-T191-07** Checkpoint de 08/01 (T242): registrar se a sequência está no prazo.

## 5. Contrato, regras e códigos de erro

Seção 8 das convenções (dados) e a matriz de permissões.

## 6. Testes

`npm run test:e2e -- decisao-reagendamento solicitacoes-reagendamento` (com `--repeat-each=3`); fluxo Maestro no emulador; teste da demonstração.

## 7. Critérios de aceite

- [ ] E2E web verde no CI e fluxo Maestro executado.
- [ ] RF24 documentado e bastão entregue a I5.

## 8. Cuidados e fora de escopo

- Atualizar, não duplicar, o cenário da Sprint 4: quem decide mudou.
- Datas relativas a hoje e dentro da janela da visita.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF24** (interface Web/Mobile; requisitos relacionados: RF12, RF18, RF19, RF23): “Permitir ao pesquisador analisar solicitações de reagendamento, aprovar um novo horário ou recusar com justificativa. O participante deve consultar a decisão no aplicativo.”

### 9.2 Critério de aceite do PBI (planejamento)

> o horário original vale enquanto o pedido está pendente; a aprovação exige participante ativo e ausência de conflito; o horário anterior fica no histórico; a recusa exige justificativa; cada pedido recebe só uma decisão; o app mostra a decisão e o horário vigente.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T191 · E2E Web e Mobile e passagem de bastão.** Primeiro escreva o fluxo completo: o participante pede no app, o pesquisador aprova um e recusa outro na web, e o app mostra as decisões. Depois atualize a demonstração e as capturas. Por fim, passe o bastão a I5: histórico de horários pronto para o painel.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
