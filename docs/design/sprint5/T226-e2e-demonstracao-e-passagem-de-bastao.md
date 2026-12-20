# T226 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 2h · **Prazo:** Qua 03/02  
> **Depende de:** T225  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o cenário Playwright que aplica um filtro no painel e confere o mesmo total no relatório, atualizar a demonstração e as capturas e passar o bastão a I2.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Convenções (seção 8): estudo "Demo - Filtros do acompanhamento" (`4001`), `R__demo_40_filtros.sql`.
- Page objects em `e2e/pages` (`PainelPage`, `RelatorioPage`).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/filtros-acompanhamento.spec.ts` | Criar | Filtro no painel e total no relatório |
| `web/ClinicalStudyPB/e2e/pages/PainelPage.ts` | Alterar | Filtro e links |
| `web/ClinicalStudyPB/e2e/pages/RelatorioPage.ts` | Alterar | Filtro herdado, impressão |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_40_filtros.sql` | Criar | Estudo `4001` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoFiltrosTest.java` | Criar | Valida a massa |
| `docs/imagens/sprint5/` | Alterar | `rf28-painel`, `rf28-relatorio`, `rf28-impressao` |
| `README.md` | Alterar | RF28 |
| `docs/sprint5/bastao-pbi-40.md` | Criar | Nota para I2 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T226-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T226-01** Cenário: o coordenador abre o painel do estudo `4001`, aplica um período e a situação `CANCELADA`, vê o total no cartão, clica no número e abre a lista com o **mesmo total**, gera o relatório (com o mesmo filtro na URL) e confere o **mesmo total**; baixa o CSV e confere a quantidade de linhas; recarrega a página e o filtro continua; aplica um período sem dados e vê a mensagem vazia.
- **RQ-T226-02** Repetir com `--repeat-each=3`.

### Demonstração e capturas
- **RQ-T226-03** `R__demo_40_filtros.sql`: um cancelamento, um reagendamento e uma retirada em datas diferentes (ids `d8500000-0000-4000-8000-0000000040NN`), idempotente; `DemoFiltrosTest` confere os totais.
- **RQ-T226-04** Capturas em `docs/imagens/sprint5/`, RF28 no README e marcado como concluído; `docs/sprint5/indicadores.md` linkado no README.

### Passagem de bastão
- **RQ-T226-05** `docs/sprint5/bastao-pbi-40.md` para **I2**: `candidatos.emEspera` entra na soma dos candidatos do painel e do relatório (T231) dentro do `FiltroDeAcompanhamento`; os filtros de situação **não** afetam o funil; o documento `indicadores.md` precisa receber a linha de `emEspera`.

## 5. Contrato, regras e códigos de erro

Parâmetros `de`, `ate`, `situacao`; seção 8 das convenções.

## 6. Testes

`npm run test:e2e -- filtros-acompanhamento` (`--repeat-each=3`); teste da demonstração.

## 7. Critérios de aceite

- [ ] O cenário Playwright confere o mesmo total no painel, na lista e no relatório.
- [ ] Demonstração e capturas atualizadas; bastão entregue a I2.

## 8. Cuidados e fora de escopo

- As datas da demonstração são fixas em relação à data da demonstração (relativas a `current_date`) para o roteiro não envelhecer.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T226 · E2E, demonstração e passagem de bastão.** Primeiro escreva o cenário Playwright que aplica um filtro no painel e confere o mesmo total no relatório. Depois atualize a demonstração e as capturas. Por fim, passe o bastão a I2.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
