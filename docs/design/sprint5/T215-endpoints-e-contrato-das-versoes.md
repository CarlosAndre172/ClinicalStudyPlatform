# T215 · Endpoints e contrato das versões

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 3h · **Prazo:** Ter 26/01  
> **Depende de:** T214  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Expor a listagem e a criação de versões (`GET` e `POST .../definicao/versoes`), incluir em cada resultado o número da versão, a unidade e os limites correspondentes, e atualizar o contrato e o Swagger.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Operações 10 e 11 das convenções; `VersaoDefinicaoResponse` (número, tipo, unidade, obrigatoria, minimo, maximo, vigente, emUso, autorNome, criadoEm).
- `ResultadoAtividadeResponse` já ganhou `versaoDefinicao`, `tipo`, `minimo` e `maximo` (seção 4.2, T203/T207/T215).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint5.yaml` | Alterar | Operações 10 e 11, `VersaoDefinicaoResponse`, campos nos resultados |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/DefinicaoAvaliacaoController.java` | Alterar | `GET` e `POST .../versoes` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VersaoDefinicaoResponse.java` | Criar | Record |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ResultadoAtividadeResponse.java` | Alterar | `versaoDefinicao`, `unidade`, `minimo`, `maximo` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/AtividadeComResultadoResponse.java` | Alterar | `definicao.versaoNumero` da vigente |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VersaoDefinicaoEndpointTest.java` | Criar | Status e perfis |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint5Test.java` | Alterar | Operações 10 e 11 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T215-NN`) precisam estar atendidos para a task ser concluída.

### Listagem e criação
- **RQ-T215-01** `GET /api/visitas/{visitaId}/acoes/{acaoId}/definicao/versoes` (`Permissoes.LEITURA`) devolve 200 com as versões **da mais recente para a mais antiga**, a vigente marcada e `emUso` por versão.
- **RQ-T215-02** `POST` (escrita de planejamento, pesquisador do estudo) recebe o mesmo corpo da definição e devolve **201** com a nova `VersaoDefinicaoResponse`; erros: 400 de validação, 403 coordenador, 404 outro estudo, 409 `ESTUDO_ENCERRADO`, `VERSAO_SEM_ALTERACAO`, `DEFINICAO_NUMERICA_SO_PARA_AVALIACAO`.

### Resultados com versão
- **RQ-T215-03** Cada resultado devolvido (aba, ficha, relatório, exportação) traz `versaoDefinicao` (número), `unidade`, `minimo`, `maximo` e `tipo` **da versão do resultado**, não da vigente.
- **RQ-T215-04** O app recebe `unidade` da versão do resultado, sem número de versão nem limites internos (RF11 do participante só precisa da unidade).

### Contrato
- **RQ-T215-05** O contrato descreve as duas operações com exemplos e inclui os campos novos nos resultados; `ContratoOpenApiSprint5Test` passa a contar 11 operações; Swagger conferido.

## 5. Contrato, regras e códigos de erro

Operações 10 e 11 e `VersaoDefinicaoResponse` (seções 2 e 4 das convenções).

## 6. Testes

`VersaoDefinicaoEndpointTest`: listagem em ordem, criação 201, erros, perfis; resultado com a versão original depois de nova versão; contrato e Swagger.

## 7. Critérios de aceite

- [ ] Listagem e criação de versões expostas e documentadas.
- [ ] Cada resultado carrega o número da versão, a unidade e os limites da sua versão.

## 8. Cuidados e fora de escopo

- Não mudar a versão de um resultado ao ler.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF30** (interface Web; requisitos relacionados: RF06, RF14, RF26, RF27): “Permitir criar novas versões das definições de avaliações, preservando a associação dos resultados anteriores à versão utilizada no registro.”

### 9.2 Critério de aceite do PBI (planejamento)

> uma definição já utilizada evolui por nova versão; versões anteriores ficam inalteradas; cada resultado identifica a versão; novos resultados usam a versão vigente; consultas históricas mostram a unidade e os limites da versão original; correções respeitam essa versão.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 11 | RF30: toda definição existente vira a versão 1 e os resultados existentes apontam para ela. Só o pesquisador cria versão, e a anterior não pode ser editada | T213 a T217 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T215 · Endpoints e contrato das versões.** Primeiro exponha a listagem e a criação de versões. Depois inclua em cada resultado o número da versão, a unidade e os limites correspondentes. Por fim, atualize o contrato e o Swagger.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
