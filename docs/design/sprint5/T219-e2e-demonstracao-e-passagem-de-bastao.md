# T219 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 2h · **Prazo:** Qui 28/01  
> **Depende de:** T218  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o cenário Playwright que cria a versão 2 e confere o resultado antigo com os limites antigos, atualizar a demonstração e as capturas e passar o bastão a I5.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Reaproveita o estudo "Demo - Avaliações numéricas" (`3701`).
- Convenções (seção 8): `R__demo_39_versoes.sql`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/versoes-definicao.spec.ts` | Criar | Cria a versão 2 e confere o antigo |
| `web/ClinicalStudyPB/e2e/pages/AbaVisitasPage.ts` | Alterar | Criar nova versão |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_39_versoes.sql` | Criar | Versão 2 da "Pressão sistólica" (`3701`) |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoVersoesTest.java` | Criar | Valida a massa |
| `docs/imagens/sprint5/` | Alterar | `rf30-versoes`, `rf30-aviso`, `rf30-relatorio` |
| `README.md` | Alterar | RF30 |
| `docs/sprint5/bastao-pbi-39.md` | Criar | Nota para I5 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T219-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T219-01** Cenário: o pesquisador abre a atividade "Pressão sistólica" (já com resultados), vê o bloqueio trocado por **Criar nova versão**, cria a **versão 2** (limites 40 a 220); a lista mostra a vigente destacada; a visita antiga continua com a unidade e os **limites da versão 1** (60 a 200) e o aviso de versão mais nova; um registro novo aceita 215 e o antigo **recusa** a correção para 215.
- **RQ-T219-02** O relatório mostra o número da versão e a unidade de cada resultado.

### Demonstração e capturas
- **RQ-T219-03** `R__demo_39_versoes.sql`: cria a versão 2 e um resultado novo nela (ids `d8500000-0000-4000-8000-0000000039NN`), idempotente; `DemoVersoesTest` confere.
- **RQ-T219-04** Capturas em `docs/imagens/sprint5/`, RF30 no README e marcado como concluído.

### Passagem de bastão
- **RQ-T219-05** `docs/sprint5/bastao-pbi-39.md` para **I5**: relatório e CSV agora trazem `versao` e `unidade`; os filtros do RF28 (PBI-40) precisam manter essas colunas; estudo `3701` reutilizável para dados de filtro.

## 5. Contrato, regras e códigos de erro

Operações 10 e 11; seção 8 das convenções.

## 6. Testes

`npm run test:e2e -- versoes-definicao` (`--repeat-each=3`); teste da demonstração.

## 7. Critérios de aceite

- [ ] Cenário Playwright cobre criar a versão 2 e conferir o resultado antigo com os limites antigos.
- [ ] Demonstração e capturas atualizadas; bastão entregue a I5.

## 8. Cuidados e fora de escopo

- Não alterar os dados das T205 e T212 do estudo `3701`.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF30** (interface Web; requisitos relacionados: RF06, RF14, RF26, RF27): “Permitir criar novas versões das definições de avaliações, preservando a associação dos resultados anteriores à versão utilizada no registro.”

### 9.2 Critério de aceite do PBI (planejamento)

> uma definição já utilizada evolui por nova versão; versões anteriores ficam inalteradas; cada resultado identifica a versão; novos resultados usam a versão vigente; consultas históricas mostram a unidade e os limites da versão original; correções respeitam essa versão.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T219 · E2E, demonstração e passagem de bastão.** Primeiro escreva o cenário Playwright que cria a versão 2 e confere o resultado antigo com os limites antigos. Depois atualize a demonstração e as capturas. Por fim, passe o bastão a I5.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
