# T192 · Contrato e transição dos pedidos pendentes

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 2h · **Prazo:** Seg 11/01  
> **Depende de:** T191  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Alterar o contrato do RF20 para que a chamada do participante efetive a retirada e devolva a participação já `RETIRADO`, definir o que acontece com os pedidos de retirada pendentes na migração e documentar os códigos de erro e o motivo opcional.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `POST /api/me/estudos/{estudoId}/pedido-retirada` (Sprint 4, operação 8) cria um pedido `PENDENTE` (`MinhaSolicitacaoResponse`, 201); o coordenador o efetiva por `POST /api/solicitacoes/{id}/retirada` (`RetiradaResponse`, 201). `PedidoRetiradaRequest` já tem `cienteDosEfeitos` e `motivo` opcional (0 a 500).
- O ajuste 15 das convenções **mantém o caminho** e troca a resposta; a regra 7 do planejamento manda manter visíveis para o coordenador os pedidos pendentes na migração.
- `MeuEstudoDetalheResponse` tem `pedidoRetiradaPendente` e `podeSolicitarRetirada`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint4.yaml` | Alterar | Operação 8: resumo, resposta `MinhaRetiradaResponse`, erros |
| `docs/api/openapi-sprint5.yaml` | Alterar | Schema `MinhaRetiradaResponse` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/MinhaRetiradaResponse.java` | Criar | Record da resposta |
| `docs/sprint5/transicao-pedidos-de-retirada.md` | Criar | O que vale para os pedidos pendentes na migração |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint4Test.java` | Alterar | Campos da resposta nova |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T192-NN`) precisam estar atendidos para a task ser concluída.

### Contrato da chamada do participante
- **RQ-T192-01** A operação 8 passa a **efetivar a retirada**: o resumo diz "Confirma e efetiva a retirada voluntária" e a resposta é **201 `MinhaRetiradaResponse`** (`solicitacao` com situação `ATENDIDA`, `situacaoParticipacao: RETIRADO`, `dataRetirada`, `visitasCanceladas`, `pedidosReagendamentoEncerrados`).
- **RQ-T192-02** O corpo continua `cienteDosEfeitos` (obrigatório `true`) e `motivo` **opcional** (0 a 500). A data da retirada é **sempre a de hoje**, definida pelo servidor.
- **RQ-T192-03** Erros da operação, na ordem da seção 5 das convenções: 404, `ESTUDO_ENCERRADO`, `PARTICIPANTE_JA_RETIRADO`, `CIENCIA_OBRIGATORIA`. O código `PEDIDO_RETIRADA_PENDENTE` deixa de ser lançado.

### Pedidos pendentes na migração (regra 7)
- **RQ-T192-04** Pedidos de retirada que estiverem `PENDENTE` quando a Sprint 5 for implantada **continuam pendentes**, visíveis na aba Solicitações, e o **coordenador** os efetiva por `POST /api/solicitacoes/{id}/retirada` (sem mudança de contrato nem de dados).
- **RQ-T192-05** Se o participante com um pedido pendente confirmar a retirada no app, a retirada é efetivada **e esse mesmo pedido** passa a `ATENDIDA` (não nasce um segundo registro).
- **RQ-T192-06** Nenhum pedido novo de retirada fica `PENDENTE`: depois da implantação, a única forma de um pedido `PENDENTE` existir é ter vindo da Release 2.
- **RQ-T192-07** Registrar a regra em `docs/sprint5/transicao-pedidos-de-retirada.md`, com a consulta SQL que lista os pedidos pendentes e o aviso a dar ao coordenador na implantação.

### Resposta do detalhe
- **RQ-T192-08** `MeuEstudoDetalheResponse` mantém `pedidoRetiradaPendente` (só para o legado) e `podeSolicitarRetirada` (verdadeiro com participação ativa e estudo não encerrado, **mesmo com pedido legado pendente**).

## 5. Contrato, regras e códigos de erro

Operação 8 alterada; `MinhaRetiradaResponse` (seção 4.1 das convenções); ajustes 15 e 16; regra 7 do planejamento.

## 6. Testes

Teste de contrato e Swagger com a resposta nova. Os testes de comportamento são da T193 e da T197.

## 7. Critérios de aceite

- [ ] O contrato descreve a retirada imediata, o motivo opcional e os erros.
- [ ] A transição dos pedidos pendentes está documentada.

## 8. Cuidados e fora de escopo

- Manter o caminho e o nome `pedido-retirada` evita quebrar o app e o Maestro de uma vez; o summary do Swagger deixa claro o novo efeito.
- A retirada direta do coordenador (RF16) não muda de contrato.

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
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T192 · Contrato e transição dos pedidos pendentes.** Primeiro altere o contrato do RF20: a chamada do participante passa a efetivar a retirada e devolver a participação já RETIRADO. Depois defina o que acontece com os pedidos de retirada pendentes na migração (regra 7). Por fim, documente os códigos de erro e o motivo opcional.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
