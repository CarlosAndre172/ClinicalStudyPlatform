# T242 · Checkpoints e acompanhamento

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 3h · **Prazo:** Sex 29/01  
> **Depende de:** T241  
> **Situação:** 📋 Entrega fora do código (especificada neste documento)

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Conferir, em cada passagem de bastão, se o PBI está na `main`, com CI verde, demonstração e nota; conduzir os checkpoints de 08/01 e 29/01 decidindo cortes quando preciso; e atualizar o burndown, guardando a imagem.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Task de **processo**, que corre ao longo de toda a Sprint (fecha em 29/01). Passagens de bastão: PBI-33 → 34 → 35 → 36 → 37 → 38 → 39 → 40 → 41 → 42, cada uma com `docs/sprint5/bastao-pbi-NN.md`.
- Checkpoints previstos: **sexta 08/01** (PBI-35 concluído) e **sexta 29/01** (início do PBI-40). A ordem de corte do planejamento: links do painel para listas filtradas (parte da T224), automação da migração no CI (parte da T235) e E2E Mobile no CI (T237); RF23 a RF31 não se cortam.
- Na Sprint 4 os registros foram `docs/sprint4/checkpoint-02-12.md` e `burndown-final.png`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/sprint5/checkpoint-08-01.md` | Criar | Registro do checkpoint de 08/01 |
| `docs/sprint5/checkpoint-29-01.md` | Criar | Registro do checkpoint de 29/01 |
| `docs/sprint5/bastao-pbi-NN.md` | Conferir | Cada passagem de bastão |
| `docs/sprint5/burndown-final.png` | Criar | Imagem do burndown |
| `docs/sprint5/burndown-analise.md` | Criar | Leitura do gráfico para a T245 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T242-NN`) precisam estar atendidos para a task ser concluída.

### Conferência em cada passagem de bastão
- **RQ-T242-01** No fim de cada janela, antes de o próximo dono começar, conferir e anotar (data e quem conferiu): **(1)** o PBI está na `main` (Pull Request integrado); **(2)** o **CI está verde** no commit da `main`; **(3)** os dados de demonstração do PBI rodam (`R__demo_NN`); **(4)** existe a **nota** `docs/sprint5/bastao-pbi-NN.md` com o que o próximo dono precisa saber.
- **RQ-T242-02** Passagem que falha em algum item **não conta como concluída**: o PBI volta ao dono, o atraso é registrado e a ordem de corte é avaliada.

### Checkpoints
- **RQ-T242-03** **08/01:** conferir se PBI-33 a PBI-35 estão na `main` e se a sequência está no prazo; **29/01:** conferir PBI-36 a PBI-39 e a abertura do PBI-40; em cada um, anotar presentes, situação por PBI (horas restantes), impedimentos, **decisão de cortes** (se houver, na ordem do planejamento) e ações com dono e prazo.
- **RQ-T242-04** Qualquer corte vira registro em `checkpoint-NN-NN.md` e ajuste nos documentos de design afetados, avisando o PO.

### Burndown
- **RQ-T242-05** Atualizar o burndown do Azure Boards a cada checkpoint e ao final; guardar a imagem final em `docs/sprint5/burndown-final.png` e a análise (ritmo, picos, atrasos por recesso, causa) em `docs/sprint5/burndown-analise.md`, usada pela T245.

## 5. Contrato, regras e códigos de erro

Planejamento (cerimônias, passagens de bastão, ordem de corte); DoD (seção 13 das convenções).

## 6. Testes

Sem código. Conferência: um registro por passagem de bastão (10) e por checkpoint (2).

## 7. Critérios de aceite

- [ ] Cada passagem de bastão foi conferida com os quatro itens.
- [ ] Os checkpoints de 08/01 e 29/01 foram conduzidos e registrados, com decisões de corte quando houve.
- [ ] Burndown atualizado e imagem guardada.

## 8. Cuidados e fora de escopo

- Aplicar a ordem de corte sem cortar RF23 a RF31.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- Entregas (seção 10): “Cada release é entregue pelo repositório no GitHub, com código-fonte e documentação daquela versão.”
- Identificação da entrega: “Criar a tag `release1`, `release2` ou `release3` apontando para a versão entregue”, “Criar uma GitHub Release associada à tag, com resumo e link para o README da entrega” e “Apresentar o sistema funcionando, demonstrando requisitos, interfaces e testes”.

### 9.2 Critério de aceite do PBI (planejamento)

> a Sprint foi planejada e acompanhada no Azure Boards; README principal e README da entrega completos; diagramas atualizados; tag e GitHub Release criadas; apresentação ensaiada.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T242 · Checkpoints e acompanhamento.** Primeiro confira em cada passagem de bastão se o PBI está na main, com CI verde, demonstração e nota. Depois conduza os checkpoints de 08/01 e 29/01, decidindo cortes se preciso. Por fim, atualize o burndown e guarde a imagem.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
