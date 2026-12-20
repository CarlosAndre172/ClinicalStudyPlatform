# T200 · Contrato e endpoints da configuração

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 3h · **Prazo:** Qui 14/01  
> **Depende de:** T199  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Expor a leitura e a gravação da definição da avaliação (`GET` e `PUT` em `/api/visitas/{visitaId}/acoes/{acaoId}/definicao`), com escrita só para o pesquisador do estudo, e documentar no contrato os códigos de erro.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Operações 7 e 8 das convenções. A leitura é `Permissoes.LEITURA`; a escrita é `ESCRITA_PLANEJAMENTO` (perfil PESQUISADOR) mais vínculo PESQUISADOR no estudo (T172/T173).
- `VisitaController` e `AcaoController`-equivalente já tratam as ações da visita prevista (`/api/visitas/{visitaId}/acoes`).
- As regras de validação ficam na T201; aqui a casca: contrato, DTOs, controlador, serviço de leitura e delegação à regra.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint5.yaml` | Alterar | Operações 7 e 8, `DefinicaoAvaliacaoRequest`/`Response`, erros |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/DefinicaoAvaliacaoController.java` | Criar | GET e PUT |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/DefinicaoAvaliacaoRequest.java` | Criar | Record com validação de campos |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/DefinicaoAvaliacaoResponse.java` | Criar | Record com `acaoId`, `versaoVigente`, `versaoNumero`, `emUso` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/DefinicaoAvaliacaoService.java` | Criar | Leitura e gravação (regras na T201) |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoEndpointTest.java` | Criar | Status e perfis |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint5Test.java` | Alterar | Operações 7 e 8 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T200-NN`) precisam estar atendidos para a task ser concluída.

### Leitura
- **RQ-T200-01** `GET /api/visitas/{visitaId}/acoes/{acaoId}/definicao` devolve 200 com `DefinicaoAvaliacaoResponse`; atividade sem linha devolve a definição **padrão** (`TEXTO`, não obrigatória, sem limites) com `emUso` correto.
- **RQ-T200-02** `emUso` é verdadeiro quando existe ao menos um resultado gravado para a atividade (insumo da T202 e da regra `DEFINICAO_JA_UTILIZADA`).
- **RQ-T200-03** 404 `RECURSO_NAO_ENCONTRADO` para visita ou ação inexistente, ação que não pertence à visita ou estudo fora do alcance da conta (T172).

### Gravação
- **RQ-T200-04** `PUT` recebe `tipo`, `unidade`, `obrigatoria`, `minimo`, `maximo` e devolve 200 com a definição gravada; é **idempotente** (mesmo corpo, mesmo resultado).
- **RQ-T200-05** Só **perfil PESQUISADOR com vínculo PESQUISADOR no estudo** grava; o coordenador recebe 403 (ele lê); pesquisador de outro estudo recebe 404.
- **RQ-T200-06** Estudo `ENCERRADO` ou `CANCELADO`: 409 `ESTUDO_ENCERRADO`, como as outras edições de planejamento.
- **RQ-T200-07** A gravação é permitida em estudos em `PLANEJAMENTO`, `RECRUTAMENTO` e `EXECUCAO` (a regra de não alterar com resultados é da T201).

### Documentação dos erros
- **RQ-T200-08** O contrato lista `MINIMO_MAIOR_QUE_MAXIMO` (400), `UNIDADE_OBRIGATORIA` (400), `DEFINICAO_NUMERICA_SO_PARA_AVALIACAO` (409), `DEFINICAO_JA_UTILIZADA` (409), além de `VALIDACAO_CAMPOS` (400), `ACESSO_NEGADO` (403) e `RECURSO_NAO_ENCONTRADO` (404), cada um com o exemplo de `ErroResponse`.
- **RQ-T200-09** O `ContratoOpenApiSprint5Test` passa a contar 8 operações.

## 5. Contrato, regras e códigos de erro

Operações 7 e 8 e `DefinicaoAvaliacao*` (seções 2 e 4 das convenções); códigos da seção 5.

## 6. Testes

`DefinicaoAvaliacaoEndpointTest`: GET 200 (padrão e configurada), PUT 200, 400 de validação, 403 coordenador, 404 outro estudo, 409 encerrado; Swagger e contrato.

## 7. Critérios de aceite

- [ ] Leitura e gravação da definição funcionam, com escrita só para o pesquisador do estudo.
- [ ] O contrato descreve a definição e os códigos de erro.

## 8. Cuidados e fora de escopo

- Não duplicar regra no controlador: delegar à T201.
- O endpoint não cria atividade; só configura uma existente.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF26** (interface Web; requisitos relacionados: RF06, RF14): “Permitir configurar avaliações numéricas com unidade de medida, obrigatoriedade e limites mínimo e máximo, validando os resultados informados.”

### 9.2 Critério de aceite do PBI (planejamento)

> a configuração impede mínimo maior que máximo; campos obrigatórios são preenchidos; valores fora dos limites são recusados com mensagem clara; valores iguais aos limites são aceitos; resultados existentes continuam consultáveis; definições com resultados não são alteradas diretamente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 9 | RF26: a configuração numérica vale para atividades da categoria avaliação clínica; as demais continuam textuais. Aceita até 2 casas decimais. Os campos obrigatórios precisam ser preenchidos: a API recusa gravar avaliação obrigatória vazia, e a visita com obrigatória sem resultado fica marcada como incompleta até o preenchimento. O desfecho continua podendo ser registrado | T199 a T203 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T200 · Contrato e endpoints da configuração.** Primeiro descreva no contrato a leitura e a gravação da definição. Depois implemente com escrita só para o pesquisador do estudo. Por fim, documente os códigos de erro (mínimo maior que máximo, unidade obrigatória, definição já utilizada).

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
