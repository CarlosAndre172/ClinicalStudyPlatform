# T218 · Testes de versionamento e migração

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 4h · **Prazo:** Qui 28/01  
> **Depende de:** T216, T217  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Cobrir o versionamento e a migração com testes: migração com resultados existentes, nova versão com limites diferentes, correção na versão antiga, registro na vigente, concorrência de criação de versões e componentes.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Testes de referência: `DefinicaoAvaliacaoServiceTest`, `ResultadoAtividadeServiceTest`, `DisparoSimultaneo`; web: `ListaVersoesDefinicao`, `AbaAvaliacoesVisita`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VersaoDefinicaoMigracaoTest.java` | Alterar | Banco populado |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoServiceTest.java` | Alterar | Versões |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VersaoDefinicaoConcorrenciaTest.java` | Criar | Criação simultânea |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoNaVersaoOriginalTest.java` | Alterar | Cenários |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VersaoDefinicaoEndpointTest.java` | Alterar | Perfis e erros |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/ListaVersoesDefinicao.test.tsx` | Alterar | Componente |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAvaliacoesVisita.test.tsx` | Alterar | Aviso de versão mais nova |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T218-NN`) precisam estar atendidos para a task ser concluída.

### Migração
- **RQ-T218-01** Com resultados existentes de texto e numéricos (incluindo correções): versão 1 por definição (mesmo id), todo resultado e toda correção ligados, **nenhum** com versão nula, valores intactos; só depois a `V8_39_2` (`NOT NULL`) aplica.

### Versões e limites
- **RQ-T218-02** Nova versão com **limites diferentes**: o registro novo usa a vigente; o resultado antigo mantém a versão 1; **correção na versão antiga** usa os limites da 1; criar versão sem alteração (`VERSAO_SEM_ALTERACAO`); editar versão anterior impossível.

### Concorrência (PostgreSQL)
- **RQ-T218-03** Duas criações simultâneas: `n+1` e `n+2`, sem 500; criação × primeiro resultado: o resultado fica inteiro numa versão; repetir 50 vezes.

### Endpoints e componentes
- **RQ-T218-04** Operações 10 e 11 (200, 201, 400, 403, 404, 409). Componentes: ação Criar nova versão, lista com vigente, aviso de versão mais nova, unidade da versão no relatório.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções; operações 10 e 11.

## 6. Testes

`./mvnw verify` (H2 e PostgreSQL) e `npm test`; cobertura de `DefinicaoAvaliacaoService` e `CorrecaoResultadoService`.

## 7. Critérios de aceite

- [ ] Migração com dados existentes, versões com limites diferentes, correção na versão antiga e registro na vigente estão testados.
- [ ] Concorrência de criação de versões testada.

## 8. Cuidados e fora de escopo

- Os testes de migração usam o dump da Release 2, não dados criados à mão.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF30** (interface Web; requisitos relacionados: RF06, RF14, RF26, RF27): “Permitir criar novas versões das definições de avaliações, preservando a associação dos resultados anteriores à versão utilizada no registro.”

### 9.2 Critério de aceite do PBI (planejamento)

> uma definição já utilizada evolui por nova versão; versões anteriores ficam inalteradas; cada resultado identifica a versão; novos resultados usam a versão vigente; consultas históricas mostram a unidade e os limites da versão original; correções respeitam essa versão.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T218 · Testes de versionamento e migração.** Escreva os testes junto com o código. Primeiro teste a migração com resultados existentes. Depois teste nova versão com limites diferentes, correção na versão antiga e registro na vigente. Por fim, escreva os testes de componente.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
