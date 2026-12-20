# T185 · Contrato e permissões da decisão

> **Sprint 5** · PBI-35 · RF24 Decisão de reagendamento pelo pesquisador  
> **Responsável:** I7 · **Estimativa:** 3h · **Prazo:** Seg 04/01  
> **Depende de:** T184  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Revisar o contrato do atendimento e da recusa do RF19 para o novo decisor (o pesquisador do estudo), descrever a consulta do histórico de horários e a verificação de conflito, e listar os códigos de erro da decisão.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `SolicitacaoController` (Sprint 4): `atendimento` e `recusa` são `Permissoes.ESCRITA_RECRUTAMENTO` (coordenador); a efetivação `.../retirada` também. `AtendimentoRequest` (`dataHora`) e `RecusaRequest` (`resposta`, 5 a 500) já existem.
- `docs/api/openapi-sprint4.yaml` descreve as operações do atendimento; `docs/api/openapi-sprint5.yaml` nasce na T174. O ajuste 13 das convenções troca o decisor; o 14 cria a verificação de conflito.
- A matriz de permissões é da T172 (I4): se ela mudar, avisar o dono.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint5.yaml` | Alterar | Operações 5 e 6, `HistoricoHorarioResponse`, `VerificacaoHorarioResponse` |
| `docs/api/openapi-sprint4.yaml` | Alterar | Perfil e erros de atendimento e recusa |
| `docs/sprint5/matriz-de-permissoes.md` | Alterar | Linhas da decisão e do histórico |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/HistoricoHorarioResponse.java` | Criar | Record (implementado na T186) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VerificacaoHorarioResponse.java` | Criar | Record (implementado na T187) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/SolicitacaoController.java` | Alterar | `@PreAuthorize` do atendimento e da recusa para `DECISAO_REAGENDAMENTO` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint5Test.java` | Alterar | Contagem 6 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T185-NN`) precisam estar atendidos para a task ser concluída.

### Decisor
- **RQ-T185-01** No `openapi-sprint4.yaml`, `POST /api/solicitacoes/{id}/atendimento` e `.../recusa` passam a perfil **PESQUISADOR do estudo da solicitação** (ajuste 13); o coordenador recebe 403. A efetivação `.../retirada` continua **COORDENADOR**.
- **RQ-T185-02** `SolicitacaoController` troca a anotação para `Permissoes.DECISAO_REAGENDAMENTO` e chama `AutorizacaoPorEstudo.exigir(estudoDa(solicitacao), DECIDIR_REAGENDAMENTO)`: pesquisador de outro estudo recebe 404.
- **RQ-T185-03** O texto das operações deixa de falar em "coordenador atende" e fala em "pesquisador decide".

### Novas consultas
- **RQ-T185-04** Operação 5: `GET /api/visitas-agendadas/{visitaAgendadaId}/historico-horarios` (`Permissoes.LEITURA`), lista de `HistoricoHorarioResponse` do mais recente ao mais antigo.
- **RQ-T185-05** Operação 6: `GET /api/solicitacoes/{solicitacaoId}/conflitos?dataHora=` (`Permissoes.LEITURA`), `VerificacaoHorarioResponse` (`conflita`, `visitaEmConflito`); `dataHora` obrigatória, 400 `PARAMETRO_INVALIDO` quando ausente ou mal formada.
- **RQ-T185-06** A implementação da operação 5 é a T186 e a da 6 é a T187; aqui só o contrato e os records.

### Erros
- **RQ-T185-07** Listar, por operação, os códigos: pedido já respondido (`SOLICITACAO_JA_RESPONDIDA`), participante inativo (`PARTICIPANTE_RETIRADO`), conflito (`CONFLITO_DE_HORARIO`), fora da janela (`DATA_FORA_DA_JANELA`), no passado (`DATA_NO_PASSADO`), estudo fora de recrutamento ou execução (`ESTUDO_FORA_DE_RECRUTAMENTO_OU_EXECUCAO`), justificativa ausente (`RESPOSTA_OBRIGATORIA`) e tipo errado (`TIPO_DE_SOLICITACAO_INCOMPATIVEL`).
- **RQ-T185-08** Atualizar o `ContratoOpenApiSprint5Test` para contar 6 operações.

### Matriz
- **RQ-T185-09** Acrescentar à matriz da T172 as linhas "decidir reagendamento" (só pesquisador do estudo) e "consultar histórico de horários" (pesquisador do estudo e coordenador). Se a matriz mudou, avisar **I4** no Pull Request.

## 5. Contrato, regras e códigos de erro

Operações 5 e 6 (seção 2 das convenções), ajustes 13 e 14, códigos da seção 5.

## 6. Testes

Teste de contrato (6 operações, campos dos records iguais aos do YAML) e Swagger. `SolicitacaoEndpointTest` ganha os casos 403 (coordenador decide) e 404 (pesquisador de outro estudo) já nesta task.

## 7. Critérios de aceite

- [ ] O contrato descreve o pesquisador como decisor e os erros da decisão.
- [ ] As operações 5 e 6 estão descritas com os DTOs.
- [ ] A matriz de permissões está atualizada.

## 8. Cuidados e fora de escopo

- Não mexer em `AtendimentoSolicitacaoService` aqui: as regras são da T187.
- A efetivação da retirada continua do coordenador (regra 7).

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

> **T185 · Contrato e permissões da decisão.** Primeiro revise o contrato de atendimento e recusa do RF19 para o novo decisor (regra 5) e para a justificativa. Depois descreva a consulta do histórico de horários de uma visita. Em seguida liste os códigos de erro (pedido já respondido, participante inativo, conflito, fora da janela, justificativa ausente). Por fim, avise o dono da T172 se a matriz de permissões precisar mudar.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
