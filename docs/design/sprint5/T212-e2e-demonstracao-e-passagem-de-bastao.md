# T212 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 2h · **Prazo:** Sex 22/01  
> **Depende de:** T211  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o cenário Playwright que corrige um resultado e abre o histórico, atualizar a demonstração e as capturas e passar o bastão a I3 para o versionamento.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Reaproveita o estudo "Demo - Avaliações numéricas" (`3701`) da T205 (convenções, seção 8).
- Page objects em `e2e/pages`; massa por API.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/correcao-resultado.spec.ts` | Criar | Corrige e abre o histórico |
| `web/ClinicalStudyPB/e2e/pages/AvaliacoesVisitaPage.ts` | Alterar | Corrigir, histórico, selo |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_38_correcoes.sql` | Criar | Resultado corrigido duas vezes no estudo `3701` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoCorrecoesTest.java` | Criar | Carrega e valida a massa |
| `docs/imagens/sprint5/` | Alterar | `rf27-corrigir`, `rf27-historico`, `rf27-ficha` |
| `README.md` | Alterar | RF27 |
| `docs/sprint5/bastao-pbi-38.md` | Criar | Nota para I3 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T212-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T212-01** Cenário: o pesquisador abre a visita realizada com resultado, clica **Corrigir**, tenta sem justificativa (erro no campo), informa o novo valor e a justificativa, salva; o selo **Corrigido** aparece; "Ver histórico" mostra valor anterior → novo, justificativa, autor e data; a ficha do participante mostra o mesmo histórico.
- **RQ-T212-02** Segundo passo: o **coordenador** abre a mesma visita e vê o histórico, mas **não** vê o botão Corrigir.

### Demonstração e capturas
- **RQ-T212-03** `R__demo_38_correcoes.sql` acrescenta ao estudo `3701` um resultado já corrigido duas vezes (ids `d8500000-0000-4000-8000-0000000038NN`), idempotente; `DemoCorrecoesTest` confere.
- **RQ-T212-04** Capturas em `docs/imagens/sprint5/`, RF27 no README e marcado como concluído.

### Passagem de bastão
- **RQ-T212-05** `docs/sprint5/bastao-pbi-38.md` para **I3**: `CorrecaoResultado` já guarda `versao_definicao_id` (opcional); a correção deve usar a **versão do resultado** (T214/T217); onde o valor e os limites aparecem; estudo `3701` reutilizado pelo PBI-39.

## 5. Contrato, regras e códigos de erro

Operação 9 e `PUT` com `justificativa`; seção 8 das convenções.

## 6. Testes

`npm run test:e2e -- correcao-resultado` (`--repeat-each=3`); teste da demonstração.

## 7. Critérios de aceite

- [ ] Cenário Playwright de correção e histórico passa.
- [ ] Demonstração e capturas atualizadas; bastão entregue a I3.

## 8. Cuidados e fora de escopo

- Não alterar os dados da T205 do estudo `3701`: apenas acrescentar.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF27** (interface Web; requisitos relacionados: RF03, RF14, RF15, RF26): “Permitir corrigir resultados de avaliações mediante justificativa, preservando os valores anteriores e identificando o responsável pela alteração.”

### 9.2 Critério de aceite do PBI (planejamento)

> só usuários autorizados corrigem; a justificativa é obrigatória; cada alteração registra valor anterior, novo valor, autor e data; o novo valor respeita as regras da avaliação; a consulta mostra o valor atual e permite ver o histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T212 · E2E, demonstração e passagem de bastão.** Primeiro escreva o cenário Playwright que corrige um resultado e abre o histórico. Depois atualize a demonstração e as capturas. Por fim, passe o bastão a I3 para o versionamento.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
