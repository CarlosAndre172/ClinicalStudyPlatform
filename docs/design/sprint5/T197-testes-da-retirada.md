# T197 · Testes da retirada

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 4h · **Prazo:** Qua 13/01  
> **Depende de:** T194, T195, T196  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir a retirada imediata com testes de efetivação completa e de reversão total, repetição, estudo encerrado, concorrência com desfecho e com reagendamento, bloqueio de novos agendamentos e testes de componente do app e da web.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `PedidoRetiradaEndpointTest`, `PedidoRetiradaConcorrenciaTest`, `SolicitacaoParticipanteServiceTest`, `EfetivacaoRetiradaTest`, `RetiradaConcorrenciaTest` e `ParticipanteRetiradoBloqueiosTest` (Sprints 3 e 4) são o ponto de partida; `DisparoSimultaneo` dispara requisições simultâneas.
- Componentes: `retirada.tsx` no app e `AbaSolicitacoes`/`FichaParticipantePage` na web.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RetiradaImediataTransacaoTest.java` | Criar | Efetivação completa e reversão |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/PedidoRetiradaEndpointTest.java` | Alterar | 201 com `MinhaRetiradaResponse`; todos os status |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/PedidoRetiradaConcorrenciaTest.java` | Alterar | Retirada × retirada, × desfecho, × reagendamento |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ParticipanteRetiradoBloqueiosTest.java` | Alterar | Bloqueios depois da retirada imediata |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoSolicitacoesTest.java` | Alterar | Pedido de retirada da demonstração |
| `mobile/ClinicalStudyPB/src/app/__tests__/retirada.test.tsx` | Alterar | Fluxo novo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/FichaParticipantePage.test.tsx` | Alterar | Retirada pelo participante |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T197-NN`) precisam estar atendidos para a task ser concluída.

### Efetivação e reversão
- **RQ-T197-01** Efetivação completa: participação `RETIRADO`, retirada com `solicitante PARTICIPANTE` e a data de hoje, visitas futuras `CANCELADA`, reagendamentos pendentes `RECUSADA` com "participante retirado", pedido `ATENDIDA`.
- **RQ-T197-02** **Desfazer total**: forçar uma falha na última etapa (por exemplo, `@MockitoSpyBean` em `FechamentoDeSolicitacoes` lançando exceção) e conferir no banco que **nada** mudou — participação, visitas, pedidos e retirada.

### Repetição e estados
- **RQ-T197-03** Segunda retirada da mesma participação: 409 `PARTICIPANTE_JA_RETIRADO` e nenhuma linha nova; retirada em estudo `ENCERRADO`: 409 `ESTUDO_ENCERRADO`; sem ciência: 400 `CIENCIA_OBRIGATORIA`; estudo de outra conta: 404.
- **RQ-T197-04** Pedido de retirada legado `PENDENTE` é reaproveitado (um só registro, `ATENDIDA`).

### Concorrência (PostgreSQL)
- **RQ-T197-05** Duas retiradas simultâneas: um 201 e um 409.
- **RQ-T197-06** Retirada × registro de desfecho da mesma visita, e retirada × reagendamento: sem 500, sem estado misto (a visita ou foi cancelada pela retirada ou teve o desfecho, nunca os dois) e sem deadlock (repetir 50 vezes).

### Bloqueios
- **RQ-T197-07** Depois da retirada: agendar, reagendar, registrar desfecho e salvar resultado de visita futura dão `PARTICIPANTE_RETIRADO`; consultar histórico e resultados anteriores continua 200.

### Componentes
- **RQ-T197-08** App: texto novo, ciência, dois passos, sucesso, falha de rede e 409. Web: aba e ficha com retirada do participante e legado pendente.

## 5. Contrato, regras e códigos de erro

Operação 8 alterada e seção 5 das convenções.

## 6. Testes

Os itens acima; `./mvnw verify` com o perfil PostgreSQL; `npm test` na web e no app. Registrar a cobertura de `SolicitacaoParticipanteService` e `RetiradaService`.

## 7. Critérios de aceite

- [ ] A efetivação completa e o desfazer total estão provados por teste.
- [ ] A concorrência com desfecho e reagendamento não gera 500 nem estado misto.

## 8. Cuidados e fora de escopo

- Testes de transação e concorrência sem `@Transactional`.
- Ajustar os testes da Sprint 4 que esperavam o pedido `PENDENTE` depois da chamada do participante.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF25** (interface Web/Mobile; requisitos relacionados: RF13, RF15, RF16, RF20): “Efetivar a retirada voluntária solicitada pelo participante, registrando a data e cancelando automaticamente suas visitas futuras pendentes.”

### 9.2 Critério de aceite do PBI (planejamento)

> a confirmação efetiva a retirada sem aprovação; a data é automática; visitas futuras pendentes são canceladas; pedidos de reagendamento pendentes são encerrados; novos agendamentos ficam bloqueados; visitas anteriores e resultados continuam no histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T197 · Testes da retirada.** Escreva os testes junto com o código. Primeiro teste a efetivação completa e o desfazer total quando uma etapa falha. Depois teste retirada repetida, estudo encerrado, concorrência com desfecho e com reagendamento, e o bloqueio de novos agendamentos. Por fim, escreva os testes de componente do app e da web.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
