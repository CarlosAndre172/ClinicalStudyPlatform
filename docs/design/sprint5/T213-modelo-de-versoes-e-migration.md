# T213 · Modelo de versões e migration

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 5h · **Prazo:** Seg 25/01  
> **Depende de:** T212  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Separar a definição da avaliação (atividade) das suas versões (número, tipo, unidade, obrigatoriedade, limites, autor e data), com a migration `V8_39_1__definition_versions.sql` que cria a versão 1 das definições existentes e liga cada resultado a ela, validar em banco populado que nenhum resultado ficou sem versão e só então tornar a ligação obrigatória (`V8_39_2`).

## 2. Contexto: o que já existe e deve ser reaproveitado

- T199 criou `definicoes_avaliacao` com as colunas de configuração e `id` igual ao da atividade; o ajuste 20 define: a **versão 1 usa o mesmo id da definição**; `resultados_atividade.versao_definicao_id` nasce opcional e vira `NOT NULL` em migration seguinte.
- Regra 11 do planejamento: toda definição existente vira a versão 1 e cada resultado fica ligado à versão com que foi registrado.
- `CorrecaoResultado.versao_definicao_id` (T206) também passa a ser preenchida.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/VersaoDefinicaoAvaliacao.java` | Criar | Entidade da versão (imutável depois de criada) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/DefinicaoAvaliacao.java` | Alterar | `versaoVigente`; sem colunas de configuração |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/ResultadoAtividade.java` | Alterar | `versaoDefinicao` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/VersaoDefinicaoAvaliacaoRepository.java` | Criar | Versões por definição; vigente |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_39_1__definition_versions.sql` | Criar | Tabela, versão 1, ligação dos resultados |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_39_2__result_version_required.sql` | Criar | `NOT NULL` da ligação |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VersaoDefinicaoMigracaoTest.java` | Criar | Migração em banco populado |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T213-NN`) precisam estar atendidos para a task ser concluída.

### Modelo
- **RQ-T213-01** `VersaoDefinicaoAvaliacao`: `id` (UUID), `definicao_id` (FK `definicoes_avaliacao`), `numero` (inteiro a partir de 1, único por definição), `tipo`, `unidade`, `obrigatoria`, `minimo`, `maximo`, `autor_id`, `criado_em`. Versões anteriores à vigente **não são editáveis** e nenhuma versão é excluída.
- **RQ-T213-02** `DefinicaoAvaliacao` passa a guardar só `id` (da atividade) e `versao_vigente` (número); as colunas de configuração saem da definição **depois** de copiadas para a versão 1.
- **RQ-T213-03** As regras de CHECK da T199 (mínimo menor ou igual ao máximo; limites só no tipo numérica) migram para a tabela de versões.

### Migration `V8_39_1__definition_versions.sql`
- **RQ-T213-04** Cria `versoes_definicao_avaliacao`; insere **uma versão 1 por definição existente com o mesmo id da definição**; define `versao_vigente = 1`; acrescenta `resultados_atividade.versao_definicao_id` (opcional, FK) e a preenche com a versão 1 da atividade do resultado; preenche `correcoes_resultado.versao_definicao_id` do mesmo modo.
- **RQ-T213-05** Atividades `AVALIACAO_CLINICA` **sem** definição (criadas depois da T199 sem passar pelo endpoint) também ganham definição e versão 1 como `TEXTO` na migration.
- **RQ-T213-06** Só depois remove da definição as colunas de configuração. Compatível com H2 e PostgreSQL (sem sintaxe específica).

### Conferência e obrigatoriedade
- **RQ-T213-07** Validar em **banco populado** (dump da Release 2 + demonstrações) que **nenhum resultado ficou sem versão**: `SELECT COUNT(*) FROM resultados_atividade WHERE versao_definicao_id IS NULL` = 0; a consulta e o resultado entram no Pull Request e em `VersaoDefinicaoMigracaoTest`.
- **RQ-T213-08** `V8_39_2__result_version_required.sql` torna `versao_definicao_id` `NOT NULL`; é migration **separada** para a conferência vir antes. Se a conferência falhar, a `V8_39_2` não é publicada e o problema é tratado antes.
- **RQ-T213-09** O código passa a preencher `versaoDefinicao` em todo resultado novo (T214).

## 5. Contrato, regras e códigos de erro

Seção 6 das convenções (migrations `V8_39_1` e `V8_39_2`), ajuste 20, regra 11 do planejamento.

## 6. Testes

`VersaoDefinicaoMigracaoTest`: banco migrado até a `V8_38_1` com resultados de texto e numéricos; depois `V8_39_1`: toda definição com versão 1 (mesmo id), todo resultado ligado, valores intactos; só então `V8_39_2`. Repetir em PostgreSQL.

## 7. Critérios de aceite

- [ ] Cada definição existente tem versão 1 e cada resultado está ligado a ela.
- [ ] Nenhum resultado ficou sem versão; só então a ligação é obrigatória.

## 8. Cuidados e fora de escopo

- Não juntar `V8_39_1` e `V8_39_2` numa só: a conferência é o motivo da separação.
- Não reescrever migrations anteriores.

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

> **T213 · Modelo de versões e migration.** Primeiro separe a definição (atividade) das suas versões: número, tipo, unidade, obrigatoriedade, limites, autor e data. Depois escreva a migration V8_39_1__definition_versions.sql, criando a versão 1 das definições existentes e ligando cada resultado a ela. Em seguida valide em banco populado que nenhum resultado ficou sem versão. Por fim, só então torne a ligação obrigatória.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
