# T198 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 2h · **Prazo:** Qua 13/01  
> **Depende de:** T197  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Atualizar o fluxo Maestro e o cenário Playwright para a retirada imediata, ajustar os dados de demonstração, salvar as capturas, atualizar o README e passar o bastão a I6.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Web: `retirada-voluntaria.spec.ts` e `retirada.spec.ts` (Sprint 4) esperam o pedido pendente e o coordenador efetivando; app: `fluxo-solicitacoes.yaml` e `e2e-release2.yaml` têm o passo do pedido de retirada.
- `R__demo_28_pedidos_retirada.sql` cria um pedido pendente (`CAND-004`) e uma retirada atendida (`CAND-005`) no estudo `2601`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/retirada-imediata.spec.ts` | Criar | Retirada pelo participante e conferência na web |
| `web/ClinicalStudyPB/e2e/tests/retirada-voluntaria.spec.ts` | Alterar | Fluxo antigo adaptado ao legado |
| `web/ClinicalStudyPB/e2e/pages/FichaParticipantePage.ts` | Alterar | Origem da retirada |
| `mobile/ClinicalStudyPB/.maestro/fluxo-retirada-imediata.yaml` | Criar | Retirada no app |
| `mobile/ClinicalStudyPB/.maestro/fluxo-solicitacoes.yaml` | Alterar | Passo da retirada |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_36_retirada_imediata.sql` | Criar | Estudo "Demo - Retirada imediata" |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_28_pedidos_retirada.sql` | Alterar | Mantém o pedido legado |
| `docs/imagens/sprint5/` | Alterar | `rf25-app-confirmacao`, `rf25-app-retirado`, `rf25-ficha`, `rf25-legado` |
| `README.md` | Alterar | RF25 |
| `docs/sprint5/bastao-pbi-36.md` | Criar | Nota para I6 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T198-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T198-01** Maestro `fluxo-retirada-imediata.yaml`: entrar como participante do estudo de demonstração, abrir "Retirar-me", marcar a ciência, confirmar nos dois passos e ver o estudo como **Retirado**; o fluxo `fluxo-solicitacoes.yaml` deixa de esperar o pedido pendente.
- **RQ-T198-02** Playwright `retirada-imediata.spec.ts` (partida montada pela API): o participante (pela API) confirma a retirada; o coordenador abre a **ficha**, vê "Retirada efetivada pelo participante", a data e o motivo; a agenda não tem mais visitas futuras do participante; o painel mostra 1 retirado.
- **RQ-T198-03** Cenário do **legado**: com um pedido pendente criado antes (script de apoio), o coordenador ainda vê **Registrar retirada** e a efetiva.

### Demonstração
- **RQ-T198-04** `R__demo_36_retirada_imediata.sql`: estudo com um participante de duas visitas futuras e um pedido de reagendamento pendente (para ver o cancelamento e o encerramento) e um pedido de retirada legado pendente; o `R__demo_28` continua carregando.

### Entrega
- **RQ-T198-05** Capturas copiadas para `docs/imagens/sprint5/`; README com o RF25 (regras, mudança de comportamento em relação à Release 2, erros, capturas); RF25 marcado como concluído.
- **RQ-T198-06** Nota `docs/sprint5/bastao-pbi-36.md` para **I6**: retirada imediata e histórico preservado, e o que mudou na aba Solicitações.

## 5. Contrato, regras e códigos de erro

Seção 8 das convenções (dados); operação 8 alterada.

## 6. Testes

`npm run test:e2e -- retirada-imediata retirada-voluntaria` (`--repeat-each=3`); fluxo Maestro no emulador; teste da demonstração.

## 7. Critérios de aceite

- [ ] E2E web e fluxo Maestro executados com a retirada imediata.
- [ ] RF25 documentado e bastão entregue a I6.

## 8. Cuidados e fora de escopo

- O Maestro não tem como desfazer a retirada: use o estudo de demonstração próprio e recrie o banco entre as execuções.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF25** (interface Web/Mobile; requisitos relacionados: RF13, RF15, RF16, RF20): “Efetivar a retirada voluntária solicitada pelo participante, registrando a data e cancelando automaticamente suas visitas futuras pendentes.”

### 9.2 Critério de aceite do PBI (planejamento)

> a confirmação efetiva a retirada sem aprovação; a data é automática; visitas futuras pendentes são canceladas; pedidos de reagendamento pendentes são encerrados; novos agendamentos ficam bloqueados; visitas anteriores e resultados continuam no histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T198 · E2E, demonstração e passagem de bastão.** Primeiro atualize o fluxo Maestro e o cenário Playwright para a retirada imediata. Depois ajuste os dados de demonstração. Por fim, salve as capturas, atualize o README e passe o bastão a I6.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
