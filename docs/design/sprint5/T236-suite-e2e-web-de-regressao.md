# T236 · Suíte E2E Web de regressão

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 3h · **Prazo:** Qui 11/02  
> **Depende de:** T234  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Reunir os cenários E2E novos à suíte existente, atualizar os que mudaram de comportamento (RF20, RF19 e RF14), rodar a suíte completa no CI e corrigir os testes instáveis.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Specs existentes em `web/ClinicalStudyPB/e2e/tests`; workflows `e2e-web.yml` e `e2e-legado.yml`; os specs novos: `papeis-por-estudo`, `duracao-conflito`, `decisao-reagendamento`, `retirada-imediata`, `avaliacao-numerica`, `correcao-resultado`, `versoes-definicao`, `filtros-acompanhamento`, `lista-espera` (convenções, seção 8).
- Comportamentos que mudaram: RF20 (retirada pelo participante efetiva na hora — T198), RF19 (decisor é o pesquisador — T191), RF14 (correção com justificativa, avaliação numérica e obrigatória — T205 e T212).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/` | Alterar | Specs antigos que mudaram de comportamento |
| `web/ClinicalStudyPB/e2e/playwright.config.ts` | Alterar | Projeto/ordem dos specs novos, retentativas |
| `web/ClinicalStudyPB/e2e/pages/` | Alterar | Page objects compartilhados |
| `.github/workflows/e2e-web.yml` | Alterar | Suíte completa |
| `docs/testes/matriz-regressao-release3.md` | Criar | Requisitos × specs |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T236-NN`) precisam estar atendidos para a task ser concluída.

### Reunir e atualizar
- **RQ-T236-01** Todos os specs novos entram na suíte (sem `test.only`, sem `skip` sem justificativa); os specs que dependiam do comportamento anterior são atualizados: `retirada-voluntaria` e `solicitacoes-reagendamento` (pesquisador decide, coordenador não vê Atender), os de resultado (justificativa e histórico), os de painel e relatório (filtros).
- **RQ-T236-02** Cada spec tem partida por API (não depende da ordem nem do perfil `demo`), como os da Sprint 4.
- **RQ-T236-03** `docs/testes/matriz-regressao-release3.md`: matriz requisito (RF01 a RF31) × spec, com os requisitos **sem** cobertura E2E apontados e justificados.

### Suíte no CI
- **RQ-T236-04** A suíte **completa** roda no CI (`e2e-web.yml`) em PostgreSQL com o perfil `demo`; o relatório HTML e os vídeos/traces de falha ficam como artefato.
- **RQ-T236-05** Meta: suíte verde **três vezes seguidas** no mesmo commit.

### Instáveis
- **RQ-T236-06** Cada teste que falhar de forma intermitente (passa e falha sem mudança de código) é registrado, a causa é encontrada (espera fixa, dado compartilhado, ordem, relógio) e corrigida; **não** aumentar retentativas para esconder: no máximo `retries: 1` no CI, com o contador de reexecuções no relatório.
- **RQ-T236-07** Lista dos instáveis e a correção em `docs/testes/matriz-regressao-release3.md`.

## 5. Contrato, regras e códigos de erro

Seção 8 das convenções (E2E); comportamentos alterados nos ajustes 13, 15, 19.

## 6. Testes

`npm run test:e2e` completo localmente e no CI, três execuções verdes; `--repeat-each=3` nos specs novos.

## 7. Critérios de aceite

- [ ] Cenários novos reunidos à suíte e os de RF20, RF19 e RF14 atualizados.
- [ ] A suíte completa roda no CI e fica verde.
- [ ] Testes instáveis corrigidos.

## 8. Cuidados e fora de escopo

- Não "consertar" teste instável com espera fixa.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- Estratégia de testes (seção 7): “Cobertura mínima de **80% das linhas do código de negócio do backend**”, “Testes automatizados de componentes nas interfaces web e mobile” e “Pelo menos um fluxo E2E automatizado na web e um no mobile”.
- Entregas (seção 10): “Os requisitos de releases anteriores devem continuar funcionando.” Vale para RF01 a RF31.

### 9.2 Critério de aceite do PBI (planejamento)

> RF01 a RF31 passam na regressão; a migração preserva os dados de um banco da Release 2; há E2E na web e no app; a cobertura de linhas do código de negócio do backend está em 80% ou mais; o sistema sobe em clone limpo; os defeitos críticos estão corrigidos.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T236 · Suíte E2E Web de regressão.** Primeiro reúna os cenários novos à suíte existente, atualizando os que mudaram de comportamento (RF20, RF19 e RF14). Depois rode a suíte completa no CI. Por fim, corrija os testes instáveis.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
