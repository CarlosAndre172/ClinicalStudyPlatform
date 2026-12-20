# T189 · App: decisão e horário vigente

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 4h · **Prazo:** Qui 07/01  
> **Depende de:** T187  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Mostrar no app, em Meus pedidos, a decisão (aprovado ou recusado), a justificativa, quando foi decidido e o horário vigente, atualizar o detalhe e a lista de próximas visitas com o horário novo ao abrir a tela e ao puxar para atualizar, e deixar claro que o horário original vale enquanto o pedido está pendente.

## 2. Contexto: o que já existe e deve ser reaproveitado

- O app tem `app/pedidos.tsx`, `components/CartaoSolicitacao.tsx`, `app/visitas/[visitaId].tsx` e `(tabs)/visitas.tsx`; `api/solicitacoes.ts` consome `GET /api/me/pedidos` (`MinhaSolicitacaoResponse`).
- `MinhaSolicitacaoResponse` já traz `situacao`, `resposta`, `respondidoEm` e `dataHoraVisita` (a data **atual** da visita). O horário vigente precisa de um campo explícito (ajuste da seção 4.2).
- A visita tem **o mesmo identificador** depois do reagendamento (regra 6), então listas e detalhe se atualizam por `visitaAgendadaId`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/MinhaSolicitacaoResponse.java` | Alterar | `horarioVigente` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/SolicitacaoParticipanteService.java` | Alterar | Preenche o horário vigente |
| `docs/api/openapi-sprint4.yaml` | Alterar | `horarioVigente` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/SolicitacaoMeEndpointTest.java` | Alterar | `horarioVigente` e decisão |
| `mobile/ClinicalStudyPB/src/components/CartaoSolicitacao.tsx` | Alterar | Decisão, justificativa, quando decidiu e horário vigente |
| `mobile/ClinicalStudyPB/src/app/pedidos.tsx` | Alterar | Atualiza ao abrir e ao puxar |
| `mobile/ClinicalStudyPB/src/app/visitas/[visitaId].tsx` | Alterar | Horário novo e aviso de pedido pendente |
| `mobile/ClinicalStudyPB/src/app/(tabs)/visitas.tsx` | Alterar | Recarrega ao focar e ao puxar |
| `mobile/ClinicalStudyPB/src/api/mocks/` | Alterar | Pedidos aprovado e recusado |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T189-NN`) precisam estar atendidos para a task ser concluída.

### API
- **RQ-T189-01** `MinhaSolicitacaoResponse.horarioVigente` (`OffsetDateTime`): a data e a hora **atuais** da visita; igual a `dataHoraVisita` em pedido pendente e recusado, e **o horário novo** em pedido aprovado. Nulo em pedido de retirada.
- **RQ-T189-02** Descrito no `openapi-sprint4.yaml` e coberto pelo teste de contrato.

### Tela de pedidos
- **RQ-T189-03** Cada cartão mostra a situação (Pendente, Aprovado, Recusado), a **resposta** do pesquisador (justificativa da recusa), **quando foi decidido** e o **horário vigente** da visita.
- **RQ-T189-04** Pedido **pendente**: texto fixo "O horário original continua valendo: {data e hora}. Você será avisado da decisão." (regra: o original vale enquanto pendente).
- **RQ-T189-05** Pedido **aprovado**: "Aprovado. Novo horário: {data e hora}."; **recusado**: "Recusado: {justificativa}. O horário original continua valendo."

### Atualização das listas
- **RQ-T189-06** O detalhe da visita e a lista de próximas visitas recarregam ao **abrir a tela** (foco) e ao **puxar para atualizar** (`RefreshControl`), mostrando o horário novo da visita aprovada e **a mesma visita**, sem duplicar.
- **RQ-T189-07** Falha de rede mantém o que está na tela e mostra "Não foi possível atualizar" com tentar de novo.

## 5. Contrato, regras e códigos de erro

`MinhaSolicitacaoResponse.horarioVigente` (seção 4.2 das convenções); regras 5 e 6 do planejamento.

## 6. Testes

Backend: pedido pendente, aprovado e recusado devolvem o horário vigente correto. App (Jest): cartão de cada situação, texto do pedido pendente, atualização ao focar e ao puxar, a visita não duplica depois do reagendamento, erro de rede.

## 7. Critérios de aceite

- [ ] O app mostra a decisão, a justificativa, o momento e o horário vigente.
- [ ] Pedido pendente deixa claro que o horário original vale.

## 8. Cuidados e fora de escopo

- Formatar no fuso da aplicação.
- O participante **não** vê o histórico de horários nem o nome de quem decidiu além do necessário ("Pesquisador do estudo").

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF24** (interface Web/Mobile; requisitos relacionados: RF12, RF18, RF19, RF23): “Permitir ao pesquisador analisar solicitações de reagendamento, aprovar um novo horário ou recusar com justificativa. O participante deve consultar a decisão no aplicativo.”

### 9.2 Critério de aceite do PBI (planejamento)

> o horário original vale enquanto o pedido está pendente; a aprovação exige participante ativo e ausência de conflito; o horário anterior fica no histórico; a recusa exige justificativa; cada pedido recebe só uma decisão; o app mostra a decisão e o horário vigente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 5 | RF24: quem decide o reagendamento passa a ser o pesquisador do estudo (hoje é o coordenador), que aprova com novo horário ou recusa com justificativa de 5 a 500 caracteres. O coordenador consulta | T185 a T189 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T189 · App: decisão e horário vigente.** Primeiro mostre em Meus pedidos a decisão (aprovado ou recusado), a justificativa, quando foi decidido e o horário vigente. Depois atualize o detalhe e a lista de próximas visitas com o horário novo ao abrir a tela e ao puxar para atualizar. Por fim, mostre que o horário original continua valendo enquanto o pedido está pendente.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
