# T208 · Endpoints, autorização e Swagger

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 3h · **Prazo:** Qui 21/01  
> **Depende de:** T207  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Expor a consulta do histórico de correções (`GET .../resultados/{acaoId}/correcoes`), aplicar a permissão do pesquisador do estudo na escrita e a leitura ao coordenador (RF03 e RF31), e atualizar o contrato e o Swagger.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Operação 9 das convenções. `ResultadoAtividadeController` tem `PUT` (`ESCRITA_RESULTADOS`) e `GET` (`LEITURA`); a escrita hoje é do pesquisador e, depois da T173, só do pesquisador do estudo.
- RF31 (por estudo) vem da T172/T173; o papel da leitura do histórico é pesquisador do estudo e coordenador.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint5.yaml` | Alterar | Operação 9, `CorrecaoResponse`, `justificativa` no `PUT` |
| `docs/api/openapi-sprint4.yaml` | Conferir | Operação do `PUT` de resultado |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/ResultadoAtividadeController.java` | Alterar | `GET .../correcoes` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/CorrecaoResponse.java` | Criar | Record |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/CorrecaoResultadoService.java` | Alterar | Consulta com `autorNome` |
| `docs/sprint5/matriz-de-permissoes.md` | Alterar | Linhas de correção e histórico |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoEndpointTest.java` | Criar | Status e perfis |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T208-NN`) precisam estar atendidos para a task ser concluída.

### Consulta do histórico
- **RQ-T208-01** `GET /api/visitas-agendadas/{visitaAgendadaId}/resultados/{acaoId}/correcoes` devolve 200 com a lista de `CorrecaoResponse` (`valorAnterior`, `valorNovo`, `justificativa`, `autorNome`, `criadoEm`, `versaoDefinicao`) em ordem **do mais antigo ao mais recente**; lista vazia quando não houve correção.
- **RQ-T208-02** 404 para visita agendada, atividade ou resultado inexistente ou estudo fora do alcance da conta.

### Permissões
- **RQ-T208-03** **Escrita** (`PUT` com correção): perfil PESQUISADOR **e** vínculo PESQUISADOR no estudo; coordenador 403; pesquisador de outro estudo 404.
- **RQ-T208-04** **Leitura do histórico:** pesquisador do estudo e coordenador (perfis e vínculos conforme a matriz); **participante e admin não** (403 pelo perfil; o participante nunca vê histórico nem autores — T210).
- **RQ-T208-05** Atualizar a matriz de permissões da T172 com as duas linhas e avisar **I4** no Pull Request.

### Contrato
- **RQ-T208-06** O contrato do `PUT` ganha `justificativa` (opcional, 5 a 500; obrigatória na alteração) e o erro `JUSTIFICATIVA_OBRIGATORIA`; a operação 9 é descrita com exemplo.
- **RQ-T208-07** `ContratoOpenApiSprint5Test` passa a contar 9 operações; Swagger conferido (resumos em português, exemplos).

## 5. Contrato, regras e códigos de erro

Operação 9 (seção 2) e `CorrecaoResponse` (seção 4.1); ajuste 19; seção 3 (autorização por estudo).

## 6. Testes

`CorrecaoEndpointTest`: 200 em ordem, vazia, 403 participante/admin/coordenador na escrita, 404 outro estudo, `JUSTIFICATIVA_OBRIGATORIA` no `PUT`; contrato e Swagger.

## 7. Critérios de aceite

- [ ] A correção e a consulta do histórico estão expostas e documentadas.
- [ ] A escrita é só do pesquisador do estudo; a leitura inclui o coordenador.

## 8. Cuidados e fora de escopo

- A resposta do histórico não vai para o app (T210).
- Sem paginação: o histórico por resultado é pequeno; registrar a decisão no contrato.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF27** (interface Web; requisitos relacionados: RF03, RF14, RF15, RF26): “Permitir corrigir resultados de avaliações mediante justificativa, preservando os valores anteriores e identificando o responsável pela alteração.”

### 9.2 Critério de aceite do PBI (planejamento)

> só usuários autorizados corrigem; a justificativa é obrigatória; cada alteração registra valor anterior, novo valor, autor e data; o novo valor respeita as regras da avaliação; a consulta mostra o valor atual e permite ver o histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 10 | RF27: só o pesquisador do estudo corrige resultados; o primeiro registro não pede justificativa e toda alteração posterior pede (5 a 500 caracteres). Estudo encerrado continua bloqueado | T206 a T210 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T208 · Endpoints, autorização e Swagger.** Primeiro exponha a correção e a consulta do histórico. Depois aplique a permissão do pesquisador do estudo (RF03 e RF31) na escrita e a leitura para coordenador. Por fim, atualize o contrato e confira o Swagger.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
