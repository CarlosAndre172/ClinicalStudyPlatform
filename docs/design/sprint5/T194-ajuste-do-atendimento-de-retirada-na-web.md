# T194 · Ajuste do atendimento de retirada na web

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 3h · **Prazo:** Ter 12/01  
> **Depende de:** T193  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Retirar da aba Solicitações a ação Registrar retirada para pedidos novos (mantendo-a para os antigos pendentes), mostrar na ficha que a retirada foi efetivada pelo participante, com data e motivo, e manter a retirada direta do coordenador como está.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `acoesDaSolicitacao` (T188) decide as ações por papel e tipo; `DialogoRetirada` e `pedidoRetirada.ts` (Sprint 3 e 4) tratam o pedido e a retirada direta; `FichaParticipantePage` mostra a retirada do participante.
- Depois da T193, um pedido de retirada novo nasce `ATENDIDA`: só existem pendentes os da Release 2.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/acoesDaSolicitacao.ts` | Alterar | `Registrar retirada` só para pedido `PENDENTE` (legado) |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/AbaSolicitacoes.tsx` | Alterar | Linha de retirada atendida: "Efetivada pelo participante" |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/FichaParticipantePage.tsx` | Alterar | Bloco da retirada com origem, data e motivo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/DialogoRetirada.tsx` | Alterar | Sem mudança de regra; texto |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/pedidoRetirada.ts` | Alterar | Origem da retirada |
| `web/ClinicalStudyPB/src/api/retirada.ts` | Alterar | `solicitante` na resposta |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/AbaSolicitacoes.test.tsx` | Alterar | Casos novos |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T194-NN`) precisam estar atendidos para a task ser concluída.

### Aba Solicitações
- **RQ-T194-01** **Registrar retirada** aparece só em pedido de retirada `PENDENTE` (legado) e só para o coordenador; pedidos de retirada `ATENDIDA` aparecem na lista como "Retirada efetivada pelo participante em {data}", sem ações.
- **RQ-T194-02** O filtro de situação continua padrão `Pendente`; pedidos de retirada novos nunca aparecem nele.
- **RQ-T194-03** A contagem de pendentes no título passa a refletir só os pendentes que existem (legados e reagendamentos).

### Ficha do participante
- **RQ-T194-04** Quando a retirada foi do participante, a ficha mostra "Retirada efetivada pelo participante no aplicativo em {data}" e o **motivo** (ou "Sem motivo informado" quando foi o texto padrão); quando foi do coordenador, mantém o texto de hoje ("Registrada pelo coordenador…").
- **RQ-T194-05** O resumo de participantes mostra a situação `Retirado` como já mostra.

### Retirada direta (RF16)
- **RQ-T194-06** O diálogo de retirada direta do coordenador, as regras (motivo de 5 a 500, data) e os erros ficam **como estão**; conferir por teste de regressão.

## 5. Contrato, regras e códigos de erro

`SolicitacaoResponse` e `RetiradaResponse` (campo `solicitante`); regra 7 do planejamento.

## 6. Testes

Componentes: pedido legado pendente com ação, pedido atendido sem ação, ficha com retirada do participante (com e sem motivo) e do coordenador, retirada direta intacta, pesquisador sem botões.

## 7. Critérios de aceite

- [ ] Pedidos novos não geram ação para o coordenador; os legados continuam efetiváveis.
- [ ] A ficha identifica quem efetivou a retirada, com data e motivo.

## 8. Cuidados e fora de escopo

- Não remover o código da efetivação pelo coordenador: ele atende o legado.
- Textos por código em `mensagensSolicitacao.ts`.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF25** (interface Web/Mobile; requisitos relacionados: RF13, RF15, RF16, RF20): “Efetivar a retirada voluntária solicitada pelo participante, registrando a data e cancelando automaticamente suas visitas futuras pendentes.”

### 9.2 Critério de aceite do PBI (planejamento)

> a confirmação efetiva a retirada sem aprovação; a data é automática; visitas futuras pendentes são canceladas; pedidos de reagendamento pendentes são encerrados; novos agendamentos ficam bloqueados; visitas anteriores e resultados continuam no histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 7 | RF25: a confirmação do participante no app efetiva a retirada na hora (hoje o coordenador efetiva). O motivo é opcional. Pedidos de retirada que estiverem pendentes na migração continuam visíveis para o coordenador efetivar | T192 a T196 |

### 9.4 Texto original da task no planejamento

> **T194 · Ajuste do atendimento de retirada na web.** Primeiro retire da aba Solicitações a ação Registrar retirada para pedidos novos, mantendo-a para os antigos pendentes. Depois mostre na ficha que a retirada foi efetivada pelo participante, com data e motivo. Por fim, mantenha a retirada direta pelo coordenador (RF16) como está.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
