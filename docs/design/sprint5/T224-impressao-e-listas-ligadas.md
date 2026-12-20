# T224 · Impressão e listas ligadas

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 3h · **Prazo:** Ter 02/02  
> **Depende de:** T223  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Mostrar na versão impressa os filtros aplicados, fazer cada número do painel abrir a lista já filtrada do mesmo jeito e conferir o layout em telas menores.

## 2. Contexto: o que já existe e deve ser reaproveitado

- O relatório tem estilo de impressão (`relatorio.css`, Sprint 4); o painel mostra cartões (`CartaoIndicador`) com links para listas (candidatos, participantes, visitas, solicitações).
- T223 entregou o filtro na URL.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/relatorio/relatorio.css` | Alterar | `@media print` com o bloco de filtros |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/relatorio/RelatorioPage.tsx` | Alterar | Bloco "Filtros aplicados" |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/painel/CartaoIndicador.tsx` | Alterar | Link para a lista com o filtro |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/painel/PainelEstudo.tsx` | Alterar | Filtro repassado aos links |
| `web/ClinicalStudyPB/src/utils/filtroNaUrl.ts` | Alterar | Monta o link de destino |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/painel/PainelEstudo.test.tsx` | Alterar | Links filtrados |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T224-NN`) precisam estar atendidos para a task ser concluída.

### Impressão
- **RQ-T224-01** A versão impressa do relatório (e do painel, quando impresso) mostra, no topo, **"Filtros aplicados"**: período ("04/01/2027 a 31/01/2027" ou "sem limite"), situações ("Todas" ou a lista) e a data/hora de geração.
- **RQ-T224-02** O bloco aparece **também sem filtro** ("Sem filtros: todo o período e todas as situações"), para o impresso ser sempre autoexplicativo.

### Números que abrem a lista
- **RQ-T224-03** Cada número do painel (realizadas, ausentes, canceladas, pendentes, atrasadas, não agendadas, reagendadas, retiradas) é **link** para a lista correspondente **com o mesmo período e situação**, e a lista mostra o mesmo total do cartão; a lista exibe o filtro e permite limpar.
- **RQ-T224-04** Números que o filtro de situação não afeta (funil, vagas) continuam levando às listas sem situação.

### Telas menores
- **RQ-T224-05** Conferir em 1366×768, 768×1024 e 375×812: o filtro quebra em linhas sem rolagem horizontal, os cartões empilham e as tabelas do relatório rolam dentro do próprio contêiner; registrar as capturas.

## 5. Contrato, regras e códigos de erro

Parâmetros e campo `filtro` da resposta.

## 6. Testes

Componente: bloco de filtros no relatório, links do painel com os parâmetros certos; verificação manual de impressão e das três larguras.

## 7. Critérios de aceite

- [ ] A impressão mostra os filtros aplicados.
- [ ] Cada número do painel abre a lista filtrada com o mesmo total.
- [ ] Layout conferido em telas menores.

## 8. Cuidados e fora de escopo

- O total do cartão e o da lista precisam coincidir: é o que a T225/T226 cobram.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T224 · Impressão e listas ligadas.** Primeiro mostre na versão impressa os filtros aplicados. Depois faça cada número do painel abrir a lista já filtrada do mesmo jeito. Por fim, confira o layout em telas menores.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
