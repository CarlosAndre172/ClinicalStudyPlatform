# T205 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 2h · **Prazo:** Ter 19/01  
> **Depende de:** T204  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o cenário Playwright da avaliação numérica (configura, tenta valor fora do limite, grava no limite), atualizar a demonstração e as capturas, e passar o bastão a I1.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Page objects do Playwright em `e2e/pages`; massa por API em `e2e/support`.
- Convenções (seção 8): `R__demo_37_avaliacao_numerica.sql`, estudo "Demo - Avaliações numéricas" (`3701`), atividades "Pressão sistólica" (mmHg, 60 a 200, obrigatória) e "Observação clínica" (texto).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/avaliacao-numerica.spec.ts` | Criar | Cenário completo |
| `web/ClinicalStudyPB/e2e/pages/AbaVisitasPage.ts` | Alterar | Configuração da avaliação |
| `web/ClinicalStudyPB/e2e/pages/AvaliacoesVisitaPage.ts` | Alterar | Campo numérico e selo |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_37_avaliacao_numerica.sql` | Criar | Estudo `3701` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoAvaliacaoNumericaTest.java` | Criar | Carrega e valida a massa |
| `docs/imagens/sprint5/` | Alterar | `rf26-configuracao`, `rf26-fora-do-limite`, `rf26-incompleta` |
| `README.md` | Alterar | RF26 |
| `docs/sprint5/bastao-pbi-37.md` | Criar | Nota para I1 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T205-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T205-01** Cenário: o pesquisador entra, abre o estudo, **configura** "Pressão sistólica" como numérica (mmHg, 60 a 200, obrigatória); abre a visita realizada, **tenta 250** e vê o erro com o intervalo no campo; tenta **vírgula** (aceita) e **200** (limite, aceito); a visita muda de incompleta para completa; tenta alterar a definição já utilizada e vê o bloqueio.
- **RQ-T205-02** Repetir com `--repeat-each=3` e sem esperas fixas.

### Demonstração e capturas
- **RQ-T205-03** `R__demo_37_avaliacao_numerica.sql`: idempotente, com uma visita realizada com resultado numérico e outra incompleta, ids `d8500000-0000-4000-8000-0000000037NN`; `DemoAvaliacaoNumericaTest` confere as contagens.
- **RQ-T205-04** Capturas copiadas para `docs/imagens/sprint5/` e referenciadas no README; RF26 marcado como concluído.

### Passagem de bastão
- **RQ-T205-05** `docs/sprint5/bastao-pbi-37.md` para **I1**: tabela `definicoes_avaliacao`, regras `RegraValorNumerico` reutilizáveis na correção (T207), formato canônico do valor, `emUso`, e o que a correção deve respeitar. Definição pronta para a correção de resultados.

## 5. Contrato, regras e códigos de erro

Operações 7 e 8; seção 8 das convenções (dados).

## 6. Testes

`npm run test:e2e -- avaliacao-numerica`; teste da demonstração; app sobe com a massa nova.

## 7. Critérios de aceite

- [ ] O cenário Playwright cobre configuração, valor fora do limite e valor no limite.
- [ ] Demonstração e capturas atualizadas; bastão entregue a I1.

## 8. Cuidados e fora de escopo

- O estudo `3701` é reutilizado pela T212 (correções): não trocar os ids.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF26** (interface Web; requisitos relacionados: RF06, RF14): “Permitir configurar avaliações numéricas com unidade de medida, obrigatoriedade e limites mínimo e máximo, validando os resultados informados.”

### 9.2 Critério de aceite do PBI (planejamento)

> a configuração impede mínimo maior que máximo; campos obrigatórios são preenchidos; valores fora dos limites são recusados com mensagem clara; valores iguais aos limites são aceitos; resultados existentes continuam consultáveis; definições com resultados não são alteradas diretamente.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T205 · E2E, demonstração e passagem de bastão.** Primeiro escreva o cenário Playwright que configura uma avaliação numérica, tenta um valor fora do limite e grava um no limite. Depois atualize a demonstração e as capturas. Por fim, passe o bastão a I1: definição pronta para a correção de resultados.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
