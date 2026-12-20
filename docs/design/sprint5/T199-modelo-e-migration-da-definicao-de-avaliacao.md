# T199 · Modelo e migration da definição de avaliação

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 3h · **Prazo:** Qui 14/01  
> **Depende de:** T198  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar o modelo da definição de avaliação de uma atividade (tipo, unidade, obrigatória, mínimo, máximo) em tabela própria, com a migration `V8_37_1__evaluation_definition.sql`, de modo que as atividades existentes continuem válidas como `TEXTO` e o RF30 possa acrescentar versões depois.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `Acao` (tabela `acoes`) é a atividade de uma visita prevista, com `categoria` (`AVALIACAO_CLINICA` entre elas); `ResultadoAtividade` guarda o `valor` como texto e a `unidade` da Sprint 3 (T109–T111).
- O planejamento pede a definição "em tabela própria" para o RF30 acrescentar versões sem refazer o modelo; o ajuste 20 das convenções detalha a troca de colunas na T213.
- Definição só faz sentido para atividade de categoria `AVALIACAO_CLINICA` (regra 9 do planejamento).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/DefinicaoAvaliacao.java` | Criar | Entidade (`id` = `acoes.id`) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/TipoDefinicao.java` | Criar | `TEXTO`, `NUMERICA` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/DefinicaoAvaliacaoRepository.java` | Criar | Busca por ação; existência de resultado |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_37_1__evaluation_definition.sql` | Criar | Tabela e preenchimento |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoMigracaoTest.java` | Criar | Migração com dados da Sprint 4 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T199-NN`) precisam estar atendidos para a task ser concluída.

### Modelo
- **RQ-T199-01** `DefinicaoAvaliacao` com `id` (**igual ao da atividade**, relação um-para-um com `Acao`), `tipo` (`TEXTO` ou `NUMERICA`, padrão `TEXTO`), `unidade` (até 20 caracteres, opcional), `obrigatoria` (boolean, padrão falso), `minimo` e `maximo` (`NUMERIC(12,2)`, anuláveis), `criado_em`, `atualizado_em`.
- **RQ-T199-02** Os limites usam **decimal exato** (`BigDecimal` no Java, `NUMERIC` no banco), nunca `double`.
- **RQ-T199-03** A tabela é **própria** (`definicoes_avaliacao`), sem colunas nas `acoes`, para a T213 acrescentar `versoes_definicao_avaliacao` sem tocar em `acoes`.

### Migration `V8_37_1__evaluation_definition.sql`
- **RQ-T199-04** Cria `definicoes_avaliacao` com FK `id → acoes(id)` `ON DELETE CASCADE`, `CHECK (tipo IN ('TEXTO', 'NUMERICA'))`, `CHECK (minimo IS NULL OR maximo IS NULL OR minimo <= maximo)` e `CHECK (tipo = 'NUMERICA' OR (minimo IS NULL AND maximo IS NULL))`.
- **RQ-T199-05** Preenche uma linha `TEXTO` (não obrigatória, sem limites) para **toda** atividade de categoria `AVALIACAO_CLINICA` existente, para os resultados antigos continuarem válidos (regra do planejamento).
- **RQ-T199-06** Atividades de outras categorias **não** ganham linha; a ausência de linha significa "sem definição" e o código trata como `TEXTO` não obrigatória.
- **RQ-T199-07** Compatível com H2 (modo PostgreSQL) e PostgreSQL: `INSERT ... SELECT` simples, sem função específica.

### Sem perda
- **RQ-T199-08** Executar a migration num banco populado pela Sprint 4 (dump das demonstrações) e conferir: nenhuma atividade ou resultado alterado, contagem de definições igual à de atividades `AVALIACAO_CLINICA`, resultados legíveis pela API.

## 5. Contrato, regras e códigos de erro

Seção 6 das convenções (banco), ajuste 20 e regra 9; regra 11 do planejamento (a base das versões).

## 6. Testes

`DefinicaoAvaliacaoMigracaoTest` com banco migrado até a `V7_30_1` e populado, depois até a `V8_37_1`; teste de repositório com os CHECK (mínimo maior que máximo rejeitado no banco).

## 7. Critérios de aceite

- [ ] A migration cria a tabela e dá definição `TEXTO` às atividades de avaliação existentes.
- [ ] Resultados antigos continuam válidos e legíveis.
- [ ] A definição está em tabela própria, preparada para versões.

## 8. Cuidados e fora de escopo

- Não colocar `tipo`/`unidade`/limites nas `acoes`: a T213 depende da tabela própria.
- Não renomear migrations da Sprint 3 e 4.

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

> **T199 · Modelo e migration da definição de avaliação.** Primeiro crie a definição de avaliação da atividade: tipo (TEXTO ou NUMERICA), unidade, obrigatória, mínimo e máximo. Depois escreva a migration V8_37_1__evaluation_definition.sql, com as atividades existentes como TEXTO, para os resultados antigos continuarem válidos. Em seguida já deixe a definição em tabela própria, para o RF30 acrescentar versões sem refazer o modelo.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
