# T204 · Testes de configuração e de limites

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 4h · **Prazo:** Ter 19/01  
> **Depende de:** T201, T202, T203  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir a configuração e os limites da avaliação numérica com testes de regra, de serviço, de endpoint, de migração com dados antigos e de componente.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Testes existentes de resultado: `ResultadoAtividadeServiceTest`, `ResultadoAtividadeEndpointTest`, `ResultadoRequestValidacaoTest`, `ResultadoAtividadeDemoTest`; web: `AbaAvaliacoesVisita.test.tsx`.
- As regras são da T201; a migration, da T199; os endpoints, da T200.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RegraValorNumericoTest.java` | Criar | Tabela de limites |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoServiceTest.java` | Criar | Configuração e bloqueio |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoEndpointTest.java` | Alterar | Perfis e erros |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ResultadoAtividadeServiceTest.java` | Alterar | Definição, obrigatoriedade, completude |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ResultadoAtividadeEndpointTest.java` | Alterar | Erros da validação |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoMigracaoTest.java` | Alterar | Dados antigos |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/FormularioDefinicaoAvaliacao.test.tsx` | Alterar | Componente |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAvaliacoesVisita.test.tsx` | Alterar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T204-NN`) precisam estar atendidos para a task ser concluída.

### Regras e limites
- **RQ-T204-01** Mínimo maior que máximo (400), mínimo igual ao máximo (aceito).
- **RQ-T204-02** Valor **igual ao mínimo** e **igual ao máximo** (aceitos), **logo abaixo** (59.99) e **logo acima** (200.01) (recusados com `VALOR_FORA_DOS_LIMITES`); 3 casas (`CASAS_DECIMAIS_EXCEDIDAS`); **texto em campo numérico** (`VALOR_NAO_NUMERICO`); vírgula na API (`VALOR_NAO_NUMERICO`).
- **RQ-T204-03** Obrigatória vazia recusada pela API (`CAMPO_OBRIGATORIO`) e apagar valor obrigatório gravado recusado (valor antigo intacto).

### Visita completa e incompleta
- **RQ-T204-04** Visita com duas obrigatórias: incompleta com uma, **completa** quando a segunda é gravada; não obrigatórias não contam; o desfecho `REALIZADA` continua permitido com a visita incompleta.

### Definição já utilizada
- **RQ-T204-05** Alterar definição com resultado → 409 `DEFINICAO_JA_UTILIZADA`; regravar a mesma definição → 200; **gravação concorrente** da definição e do primeiro resultado serializada (sem 500, sem resultado fora dos limites).

### Endpoints e migração
- **RQ-T204-06** Todos os status das operações 7 e 8 (200, 400, 403 coordenador, 404 outro estudo, 409), `ResultadoAtividadeEndpointTest` com os códigos novos.
- **RQ-T204-07** Migração com dados antigos: resultados de texto livre continuam legíveis; atividade antiga vira `TEXTO` e aceita o mesmo valor que aceitava.

### Componentes
- **RQ-T204-08** Formulário (tipo, unidade, bloqueio, erros no campo) e aba Avaliações (campo por tipo, intervalo, selo obrigatória, bloqueio de salvar em branco, vírgula convertida).

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções.

## 6. Testes

`./mvnw verify` (H2 e PostgreSQL) e `npm test` na web. Registrar a cobertura de `RegraValorNumerico`, `RegraDefinicaoAvaliacao` e `DefinicaoAvaliacaoService`.

## 7. Critérios de aceite

- [ ] Todos os casos de limite e de obrigatoriedade estão cobertos.
- [ ] A migração com dados antigos é testada.

## 8. Cuidados e fora de escopo

- Testes de concorrência sem `@Transactional`.
- Usar `BigDecimal` nos testes de limite, nunca `double`.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF26** (interface Web; requisitos relacionados: RF06, RF14): “Permitir configurar avaliações numéricas com unidade de medida, obrigatoriedade e limites mínimo e máximo, validando os resultados informados.”

### 9.2 Critério de aceite do PBI (planejamento)

> a configuração impede mínimo maior que máximo; campos obrigatórios são preenchidos; valores fora dos limites são recusados com mensagem clara; valores iguais aos limites são aceitos; resultados existentes continuam consultáveis; definições com resultados não são alteradas diretamente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T204 · Testes de configuração e de limites.** Escreva os testes junto com o código. Primeiro teste mínimo maior que máximo, valor igual ao mínimo e ao máximo, logo abaixo e logo acima, texto em campo numérico, obrigatória vazia (recusada pela API), visita incompleta e depois completa, e definição já utilizada. Depois teste os endpoints e a migração com dados antigos. Por fim, escreva os testes de componente.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
