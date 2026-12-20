# T211 · Testes da correção

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 3h · **Prazo:** Sex 22/01  
> **Depende de:** T209, T210  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir a correção de resultado com testes de justificativa ausente, valor fora do limite, correções em sequência e simultâneas, permissão só do pesquisador do estudo e componentes.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Testes de referência: `ResultadoAtividadeEndpointTest`, `DisparoSimultaneo` para concorrência, `PedidoRetiradaConcorrenciaTest`.
- Regra da T207, endpoints da T208, telas da T209, conferências da T210.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoResultadoServiceTest.java` | Alterar | Regras e sequência |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoConcorrenciaTest.java` | Criar | Duas correções simultâneas |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoEndpointTest.java` | Alterar | Permissões por estudo |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ResultadoAtividadeEndpointTest.java` | Alterar | Primeiro registro sem justificativa |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/DialogoCorrigirResultado.test.tsx` | Alterar | Componente |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAvaliacoesVisita.test.tsx` | Alterar | Selo e histórico |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T211-NN`) precisam estar atendidos para a task ser concluída.

### Justificativa e limites
- **RQ-T211-01** Justificativa ausente, em branco, com 4 e com 501 caracteres (400 `JUSTIFICATIVA_OBRIGATORIA` ou `VALIDACAO_CAMPOS`); com 5 e 500 (aceita). **Primeiro registro** sem justificativa (201).
- **RQ-T211-02** Valor novo fora do limite (400) e **o valor atual permanece**; texto em campo numérico; vazio em obrigatória (`CAMPO_OBRIGATORIO`).

### Sequência e simultaneidade
- **RQ-T211-03** Três correções em sequência: histórico com três linhas, cada uma com o anterior igual ao novo da correção anterior.
- **RQ-T211-04** **Duas correções simultâneas** (`DisparoSimultaneo`, PostgreSQL): as duas gravadas, em ordem, o valor final é o da última, nenhum 500, nenhuma linha com "valor anterior" inconsistente (repetir 50 vezes).

### Permissão
- **RQ-T211-05** Só o pesquisador **do estudo** corrige: coordenador 403, participante 403, pesquisador de outro estudo 404, admin 403; leitura do histórico: coordenador e pesquisador do estudo 200.

### Estados
- **RQ-T211-06** Estudo encerrado (409), participante retirado (409), visita não realizada (409), valor igual ao atual (200, sem registro).

### Componentes
- **RQ-T211-07** Diálogo de correção (botão desabilitado, erros no campo, vírgula), selo e histórico em ordem, ficha com histórico.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções; operação 9.

## 6. Testes

`./mvnw verify` com PostgreSQL e `npm test`; registrar a cobertura de `CorrecaoResultadoService`.

## 7. Critérios de aceite

- [ ] Justificativa, limites, sequência, concorrência e permissões estão cobertos.
- [ ] Testes de componente do diálogo, selo e histórico passam.

## 8. Cuidados e fora de escopo

- Concorrência sem `@Transactional` no teste.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF27** (interface Web; requisitos relacionados: RF03, RF14, RF15, RF26): “Permitir corrigir resultados de avaliações mediante justificativa, preservando os valores anteriores e identificando o responsável pela alteração.”

### 9.2 Critério de aceite do PBI (planejamento)

> só usuários autorizados corrigem; a justificativa é obrigatória; cada alteração registra valor anterior, novo valor, autor e data; o novo valor respeita as regras da avaliação; a consulta mostra o valor atual e permite ver o histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T211 · Testes da correção.** Escreva os testes junto com o código. Primeiro teste justificativa ausente, valor fora do limite, correções em sequência e simultâneas. Depois teste que só o pesquisador do estudo corrige. Por fim, escreva os testes de componente.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
