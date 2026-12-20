# T216 · Telas de versões

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 4h · **Prazo:** Qua 27/01  
> **Depende de:** T215  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Trocar o bloqueio da T202 pela ação Criar nova versão, mostrar a lista de versões com a vigente destacada, exibir unidade e limites da versão de cada resultado na aba Avaliações, no histórico e no relatório, e avisar na tela quando o formulário usar uma versão mais nova que a dos resultados anteriores.

## 2. Contexto: o que já existe e deve ser reaproveitado

- T202: formulário bloqueado com resultados; T203: aba Avaliações; T209: histórico de correções; `RelatorioPage` mostra os resultados.
- Endpoints das operações 10 e 11.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/FormularioDefinicaoAvaliacao.tsx` | Alterar | Ação Criar nova versão no lugar do bloqueio |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/ListaVersoesDefinicao.tsx` | Criar | Lista com a vigente destacada |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAvaliacoesVisita.tsx` | Alterar | Unidade e limites da versão do resultado; aviso |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/HistoricoCorrecoes.tsx` | Alterar | Unidade e limites da versão |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/relatorio/RelatorioPage.tsx` | Alterar | Unidade e versão por resultado |
| `web/ClinicalStudyPB/src/api/avaliacoes.ts` | Alterar | `listarVersoes`, `criarVersao` |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/ListaVersoesDefinicao.test.tsx` | Criar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T216-NN`) precisam estar atendidos para a task ser concluída.

### Criar nova versão
- **RQ-T216-01** Com `emUso`, em vez de campos desabilitados: o formulário mostra a versão vigente em leitura e o botão **Criar nova versão**, que abre os campos preenchidos com a vigente; ao salvar, chama `POST .../versoes`. Sem resultados, a edição continua direta (T202).
- **RQ-T216-02** Explicar: "Resultados já registrados continuam com a versão em que foram gravados."
- **RQ-T216-03** Erros no campo (T202) e `VERSAO_SEM_ALTERACAO` como aviso ("Nenhuma alteração em relação à versão vigente").

### Lista de versões
- **RQ-T216-04** Lista em ordem decrescente: número, data, autor, resumo (tipo, unidade, limites, obrigatória), e **destaque** da vigente ("Vigente"); a versão anterior é só leitura.

### Resultados e versões
- **RQ-T216-05** Aba Avaliações, histórico de correções e relatório mostram, para cada resultado, **unidade e limites da versão do resultado** e o número da versão ("v1"), sem misturar unidades entre versões no mesmo quadro.
- **RQ-T216-06** **Aviso** quando o formulário de registro usa uma versão mais nova que a dos resultados anteriores da mesma atividade ("Esta avaliação está na versão 2; resultados anteriores usam a versão 1 (mmHg, 60 a 200)").

## 5. Contrato, regras e códigos de erro

Operações 10 e 11; campos de versão nos resultados.

## 6. Testes

Componente: ação Criar nova versão, lista com vigente destacada, versão anterior somente leitura, aviso de versão mais nova, relatório com unidade por versão, erro `VERSAO_SEM_ALTERACAO`.

## 7. Critérios de aceite

- [ ] A ação Criar nova versão substitui o bloqueio e a lista destaca a vigente.
- [ ] Unidade e limites da versão aparecem em aba, histórico e relatório; há aviso de versão mais nova.

## 8. Cuidados e fora de escopo

- Não recalcular nem reformatar resultados antigos com a versão vigente.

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

### 9.4 Texto original da task no planejamento

> **T216 · Telas de versões.** Primeiro troque o bloqueio da T202 pela ação Criar nova versão. Depois mostre a lista de versões com a vigente destacada. Em seguida, na aba Avaliações, no histórico e no relatório, mostre a unidade e os limites da versão de cada resultado. Por fim, avise na tela quando o formulário usar uma versão mais nova que a dos resultados anteriores.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
