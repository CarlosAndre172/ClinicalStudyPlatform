# T220 · Definição dos filtros e indicadores

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 2h · **Prazo:** Sex 29/01  
> **Depende de:** T219  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Documentar em `docs/sprint5/indicadores.md` o que cada número do painel e do relatório conta quando os filtros de período e situação são aplicados (incluindo reagendamentos e retiradas), definir o que o filtro de situação **não** afeta (como o funil de recrutamento) e validar tudo com o PO.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `docs/sprint4/indicadores-do-painel.md` e `docs/sprint4/conteudo-do-relatorio.md` definem os números sem filtro; o relatório da Sprint 4 já aceita `de` e `ate`, o painel não aceita filtro.
- Ajuste 21 das convenções: parâmetros `de`, `ate` e `situacao` (repetível) com seis valores `REALIZADA`, `AUSENTE`, `CANCELADA`, `PENDENTE`, `ATRASADA`, `NAO_AGENDADA`, valendo para painel, relatório e os dois CSV.
- Esta task **só escreve o documento**; o código vem na T221 e depois. É a fonte da verdade dos testes de consistência (T225).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/sprint5/indicadores.md` | Criar | Definição de cada número com e sem filtro |
| `docs/sprint4/indicadores-do-painel.md` | Conferir | Base das definições sem filtro |
| `docs/sprint4/conteudo-do-relatorio.md` | Conferir | Base do relatório |
| `docs/sprint5/bastao-pbi-39.md` | Conferir | Colunas `versao` e `unidade` do CSV |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T220-NN`) precisam estar atendidos para a task ser concluída.

### Conteúdo do documento
- **RQ-T220-01** Uma tabela por tela (painel, relatório, CSV de recrutamento, CSV de acompanhamento) com, para **cada número**: o que conta, **qual data** o filtro de período compara, qual **situação** o filtro de situação compara e o exemplo numérico.
- **RQ-T220-02** Data de cada contagem: visita (data e hora **da visita**; visita reagendada conta pela **data atual**), cancelamento e retirada (data do **cancelamento/da retirada**), reagendamento (data da **decisão** ou do reagendamento direto), candidato (data da **mudança de situação** quando o relatório já a usa; senão a de criação — manter o comportamento da Sprint 4 e dizer qual).
- **RQ-T220-03** Período aberto em um dos lados (`de` ou `ate` ausente) vale como "sem limite"; os dois extremos são **inclusivos**; `de` maior que `ate` é erro (T222). Fuso: `America/Fortaleza`, dia inteiro.

### Reagendamentos e retiradas
- **RQ-T220-04** **Reagendadas**: quantidade de **visitas** reagendadas (cada visita uma vez, mesmo reagendada várias vezes), contadas pela data do último reagendamento dentro do período, usando o histórico de horários da T186.
- **RQ-T220-05** **Retiradas no período**: participantes retirados cuja data da retirada está no período; o relatório lista quem e o solicitante.
- **RQ-T220-06** **Canceladas** separadas das pendentes: visita `CANCELADA` pela retirada ou cancelamento não entra em `PENDENTE`.

### O que o filtro de situação não afeta
- **RQ-T220-07** O filtro de **situação** vale só para os números de **visitas** e para as listas de visitas; **não afeta** o funil de recrutamento (candidatos por situação), as vagas (ativos, retirados, limite), os pedidos pendentes por tipo nem o cabeçalho do relatório. O filtro de **período** afeta candidatos (quando já filtravam), visitas, reagendamentos e retiradas conforme a tabela.
- **RQ-T220-08** Situação `ATRASADA` e `PENDENTE` dependem de "agora" (`geradoEm`); com período, valem só visitas `AGENDADA` dentro do período.
- **RQ-T220-09** Uma visita é contada **uma vez** em cada número, nunca duplicada por ter sido reagendada.

### Validação
- **RQ-T220-10** O documento termina com a lista de decisões que precisam do PO e a data/pessoa que validou; **a T221 só começa depois da validação** (registrar no Pull Request).

## 5. Contrato, regras e códigos de erro

Ajuste 21 das convenções; regra 6 do planejamento (histórico de horários da visita, que mantém o mesmo identificador).

## 6. Testes

Sem código. A conferência é uma tabela de exemplo numérico que a T225 reproduz em teste: o mesmo cenário (cancelamento, reagendamento, retirada) com os totais esperados escritos no documento.

## 7. Critérios de aceite

- [ ] O documento define cada número com os filtros, incluindo reagendamentos e retiradas.
- [ ] Está dito o que o filtro de situação não afeta.
- [ ] O PO validou antes da T221 começar.

## 8. Cuidados e fora de escopo

- Não inventar contagem nova: só o que o planejamento pede (reagendadas, retiradas por data, canceladas separadas).

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 6 | RF24: o horário anterior é guardado em um histórico de horários da visita; a visita mantém o mesmo identificador | T186, T220 |

### 9.4 Texto original da task no planejamento

> **T220 · Definição dos filtros e indicadores.** Primeiro escreva em docs/sprint5/indicadores.md o que cada número conta com os filtros de período e situação, incluindo reagendamentos (quantidade de visitas reagendadas) e retiradas. Depois defina o que o filtro de situação não afeta, como o funil de recrutamento. Por fim, valide com o PO.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
