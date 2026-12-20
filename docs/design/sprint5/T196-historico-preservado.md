# T196 · Histórico preservado

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 2h · **Prazo:** Qua 13/01  
> **Depende de:** T193  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Conferir que o histórico do participante, na web e no app, continua mostrando as visitas anteriores e os resultados depois da retirada, que o relatório e o painel identificam o retirado e registrar o que for ajustado.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `HistoricoParticipanteService` (web, ficha) e `MinhasVisitasService` (app, histórico) montam o histórico; `PainelService` conta `participantes.retirados` e `visitas.canceladas`; `RelatorioService` lista `retiradas` com `solicitante`.
- A retirada cancela visitas **futuras pendentes**; as realizadas, ausentes e os resultados não podem mudar (RF16).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/HistoricoParticipanteService.java` | Conferir | Visitas e resultados anteriores continuam |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/MinhasVisitasService.java` | Conferir | Histórico do app |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/PainelService.java` | Conferir | `retirados`, `canceladas` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/RelatorioService.java` | Conferir | Retiradas por solicitante |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/HistoricoPreservadoAposRetiradaTest.java` | Criar | Cenário completo |
| `docs/sprint5/historico-preservado.md` | Criar | O que foi conferido e ajustado |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T196-NN`) precisam estar atendidos para a task ser concluída.

### Histórico do participante
- **RQ-T196-01** Depois da retirada **imediata**, a ficha na web e o histórico no app continuam mostrando as visitas `REALIZADA` e `AUSENTE` anteriores, os resultados registrados e as visitas canceladas pela retirada (com o motivo "retirada do estudo").
- **RQ-T196-02** As visitas futuras canceladas **não** aparecem como pendentes nem em "próximas visitas" do app.
- **RQ-T196-03** O app não perde o acesso de leitura ao estudo `RETIRADO`: o detalhe e o histórico continuam abrindo (sem ações).

### Painel e relatório
- **RQ-T196-04** O painel conta o participante em `retirados` (e fora de `ativos`) e as visitas canceladas em `canceladas`; o relatório lista a retirada com `solicitante: PARTICIPANTE`, a data e o motivo.
- **RQ-T196-05** Os números do painel e do relatório continuam iguais (teste de consistência da Sprint 4 sem mudar).

### Registro
- **RQ-T196-06** Registrar em `docs/sprint5/historico-preservado.md` o que foi conferido e cada ajuste feito (se houver), com o teste que o prova.

## 5. Contrato, regras e códigos de erro

Seção 4 das convenções; regras do RF16 (Sprint 3) e critério do PBI-36 ("visitas anteriores e resultados continuam no histórico").

## 6. Testes

`HistoricoPreservadoAposRetiradaTest`: participante com uma visita realizada com resultado, uma ausente e duas futuras; retirada imediata; conferir ficha, histórico do app, painel e relatório. Reaproveitar `RelatorioPainelConsistenciaTest`.

## 7. Critérios de aceite

- [ ] Histórico e resultados anteriores preservados na web e no app.
- [ ] Painel e relatório identificam o retirado e seguem iguais.

## 8. Cuidados e fora de escopo

- Esta task é de conferência: só altere código se o teste mostrar defeito, e registre.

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

> **T196 · Histórico preservado.** Primeiro confira que o histórico do participante, na web e no app, continua mostrando visitas anteriores e resultados. Depois confirme que o relatório e o painel identificam o retirado. Por fim, registre o que for ajustado.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
