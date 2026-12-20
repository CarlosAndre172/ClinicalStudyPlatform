# T188 · Aba Solicitações para o pesquisador

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 4h · **Prazo:** Qua 06/01  
> **Depende de:** T187  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Liberar Aprovar e Recusar para o pesquisador do estudo e deixar o coordenador em modo consulta, mostrar no diálogo a janela válida, a data preferida e os conflitos, exibir o histórico de horários e tratar os erros 409 sem perder o que foi digitado.

## 2. Contexto: o que já existe e deve ser reaproveitado

- A aba Solicitações (Sprint 4, T132) decide as ações por `acoesDaSolicitacao`; hoje o coordenador atende e recusa e o pesquisador só consulta. `DialogoAtender` usa `FormularioDataHora` com a janela do item; `DialogoRecusar` exige resposta de 5 a 500.
- O papel no estudo vem da sessão (T175). O coordenador mantém "Registrar retirada" para pedidos de retirada pendentes (legados).
- `VisitaAgendadaPage` e `FichaParticipantePage` são onde o histórico de horários aparece.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/AbaSolicitacoes.tsx` | Alterar | Ações por papel; texto de consulta para o coordenador |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/acoesDaSolicitacao.ts` | Alterar | Função única: quem pode o quê por tipo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/DialogoAtender.tsx` | Alterar | Janela, preferência e conflitos |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/DialogoRecusar.tsx` | Alterar | Mesma validação, novo decisor |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/solicitacoes/mensagensSolicitacao.ts` | Alterar | Conflito, fora da janela, participante retirado |
| `web/ClinicalStudyPB/src/api/solicitacoes.ts` | Alterar | `conflitos(solicitacaoId, dataHora)` |
| `web/ClinicalStudyPB/src/api/agendamento.ts` | Alterar | `historicoHorarios(visitaAgendadaId)` |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/HistoricoHorarios.tsx` | Criar | Lista de horários anteriores |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/VisitaAgendadaPage.tsx` | Alterar | Inclui o histórico |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/FichaParticipantePage.tsx` | Alterar | Inclui o histórico por visita |
| `web/ClinicalStudyPB/src/mocks/handlers.ts` | Alterar | Respostas simuladas |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T188-NN`) precisam estar atendidos para a task ser concluída.

### Permissões na aba
- **RQ-T188-01** `acoesDaSolicitacao(solicitacao, papel)` devolve **Atender** e **Recusar** para o `PESQUISADOR` do estudo, em pedido de reagendamento pendente; o `COORDENADOR` não recebe ações de reagendamento e vê "A decisão dos pedidos de reagendamento é do pesquisador do estudo."
- **RQ-T188-02** O coordenador mantém a ação **Registrar retirada** só em pedido de retirada pendente (legado, regra 7); o pesquisador não a tem.
- **RQ-T188-03** A aba continua visível para pesquisador e coordenador (`abas.ts`), com a contagem de pendentes no título.

### Diálogo Atender
- **RQ-T188-04** Mostra a **janela válida** da visita, o motivo, a **data preferida** (se estiver na janela, é o valor inicial) e o horário atual.
- **RQ-T188-05** Ao escolher data e hora, consulta a operação 6 (com *debounce*) e exibe, antes do envio, "Conflito com «Retorno A» do estudo «X»" ou "Horário livre". O envio **não** é bloqueado pelo aviso: a API decide.
- **RQ-T188-06** Erros 409 (`CONFLITO_DE_HORARIO`, `DATA_FORA_DA_JANELA`, `SOLICITACAO_JA_RESPONDIDA`, `PARTICIPANTE_RETIRADO`) aparecem no diálogo, **sem perder** a data e a hora digitadas; `SOLICITACAO_JA_RESPONDIDA` recarrega a lista.

### Histórico de horários
- **RQ-T188-07** O detalhe da visita agendada e a ficha do participante mostram a lista "Horários anteriores" (anterior → novo, origem Coordenador ou Pedido, autor e data), vinda da operação 5; sem linhas, "Sem alterações registradas".

### Acessibilidade e estados
- **RQ-T188-08** Diálogos com `role="dialog"`, foco no primeiro campo e `Escape` para fechar (como na Sprint 4); estados de carregamento, vazio, erro e somente leitura em todos os componentes novos.

## 5. Contrato, regras e códigos de erro

Operações 5 e 6; `SolicitacaoResponse` com `decididoPor` e `historicoHorarios` (seção 4.2 das convenções); erros da seção 5.

## 6. Testes

Componentes: ações por papel (pesquisador, coordenador, pesquisador de outro estudo), diálogo com conflito, com 409 mantendo os valores, histórico com e sem linhas. A bateria completa é a T190.

## 7. Critérios de aceite

- [ ] O pesquisador aprova e recusa; o coordenador só consulta (e efetiva retiradas legadas).
- [ ] O diálogo mostra janela, preferência e conflito antes de enviar.
- [ ] O histórico de horários aparece na visita e na ficha.

## 8. Cuidados e fora de escopo

- A verificação de conflito do diálogo é só aviso; não repetir a regra no cliente.
- Campo de visita é nulo no pedido de retirada: não quebrar a linha.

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

### 9.4 Texto original da task no planejamento

> **T188 · Aba Solicitações para o pesquisador.** Primeiro libere os botões Aprovar e Recusar para o pesquisador do estudo e deixe o coordenador em modo consulta. Depois mostre no diálogo a janela válida, a data preferida e os conflitos. Em seguida exiba o histórico de horários no detalhe da visita e na ficha do participante. Por fim, trate os erros 409 sem perder o que foi digitado.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
