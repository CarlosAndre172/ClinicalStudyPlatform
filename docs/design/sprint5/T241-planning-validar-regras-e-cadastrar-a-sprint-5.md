# T241 · Planning: validar regras e cadastrar a Sprint 5

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 3h · **Prazo:** Ter 15/12  
> **Depende de:** Nenhuma  
> **Situação:** 📋 Entrega fora do código (especificada neste documento)

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Levar as regras do planejamento à reunião de Planning, registrar a resposta a cada uma e corrigir as tasks afetadas; confirmar o nome e a data da entrega e os recessos; cadastrar a iteração, os PBIs, as tasks e as dependências no Azure DevOps; e registrar a capacidade e o carry-over da Sprint 4 em `docs/sprint5/ata-planning-sprint5.md`.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Task de **processo**: o resultado é a ata, o cadastro no Azure Boards e os ajustes nos documentos. Fecha **no mesmo dia (terça 15/12/2026)**, porque I4 começa o PBI-33 logo depois (T171 depende desta).
- O planejamento diz: o nome da entrega (`release3`), a data e os recessos (24 e 25/12, 01/01 e Carnaval 08 e 09/02) **não estão no backlog** e precisam ser confirmados aqui.
- As 13 regras do planejamento e os 26 ajustes de `00-convencoes-e-contrato-compartilhado.md` são o roteiro; os ajustes 3, 4, 7, 13 e 17 pedem confirmação do PO.
- O planejamento em si (documento do Word) ainda **não está no repositório**: esta task o versiona como `docs/sprint5/Planejamento_Sprint_5_ClinicalStudyPB.md`, como na Sprint 4.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/sprint5/ata-planning-sprint5.md` | Criar | Ata: regras, respostas, datas, capacidade, carry-over |
| `docs/sprint5/Planejamento_Sprint_5_ClinicalStudyPB.md` | Criar | Planejamento versionado, com as correções da reunião |
| `docs/design/sprint5/` | Alterar | Documentos de design afetados pelas respostas |
| `Azure DevOps` | Cadastrar | Iteração, 11 PBIs, 77 tasks, dependências |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T241-NN`) precisam estar atendidos para a task ser concluída.

### Regras na reunião
- **RQ-T241-01** Levar as **13 regras** (e os ajustes 3, 4, 7, 13 e 17 das convenções) e registrar na ata, **para cada uma**: a pergunta, a resposta, quem respondeu e a decisão (`aceita`, `aceita com ajuste`, `rejeitada`).
- **RQ-T241-02** **Corrigir as tasks afetadas** no mesmo dia: cada resposta que muda uma task é refletida no documento de design da task e nas convenções (e avisa o dono); as regras 5, 7 e 8 (decisão do pesquisador, retirada imediata, vaga ocupada) **precisam** estar respondidas antes de I4 começar.

### Datas e recessos
- **RQ-T241-03** Confirmar e registrar: nome da entrega (`release3`), data de entrega (**terça 16/02/2027**), período da Sprint (**15/12/2026 a 16/02/2027**), recessos (24 e 25/12, 01/01, 08 e 09/02), congelamento de funcionalidades (**quarta 10/02**) e de código (**sexta 12/02, 18h**), checkpoints (**08/01 e 29/01**).
- **RQ-T241-04** Se algo mudar, ajustar a tabela de janelas, o calendário e os prazos das tasks (documentos de design e Azure).

### Cadastro no Azure DevOps
- **RQ-T241-05** Criar a iteração **Sprint 5** (15/12/2026 a 16/02/2027) em Project Settings > Project configuration > Iterations; os **11 PBIs** (PBI-33 a PBI-43) com descrição, prioridade, critérios de aceitação e janela, associados à Sprint 5; as **77 tasks** (T171 a T247) como filhas dos PBIs, com Assigned To e Remaining Work em horas (total **264 h**); as dependências com **Predecessor/Successor**, incluindo as passagens de bastão entre PBIs.
- **RQ-T241-06** Conferir por consulta: 11 PBIs, 77 tasks, soma de horas 264, nenhuma task sem dono e sem dependência quando tem.

### Capacidade e carry-over
- **RQ-T241-07** Registrar a capacidade (7 pessoas × 12 h/semana × cerca de 8 semanas úteis = **672 h** contra **264 h** planejadas; margem de **408 h**, cerca de 61%) e a disponibilidade real informada por cada integrante.
- **RQ-T241-08** Levantar o **carry-over da Sprint 4** (itens abertos de `docs/sprint4/problemas-conhecidos-release2.md` e do Azure) com decisão para cada um (entra na Sprint 5, vai ao backlog ou é descartado).

## 5. Contrato, regras e códigos de erro

Planejamento da Sprint 5, seções de regras, ordem de corte, cerimônias e DoD.

## 6. Testes

Sem código. Conferência no Azure (consultas) e leitura da ata pelo PO.

## 7. Critérios de aceite

- [ ] Cada regra tem resposta registrada e as tasks afetadas foram corrigidas.
- [ ] Nome e data da entrega e os recessos confirmados.
- [ ] Iteração, PBIs, tasks e dependências cadastrados no Azure DevOps.
- [ ] Capacidade e carry-over registrados na ata.

## 8. Cuidados e fora de escopo

- Fechar no mesmo dia: I4 está parado esperando esta task.
- Não alterar o escopo (RF23 a RF31) sem aprovação do PO.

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

> **T241 · Planning: validar regras e cadastrar a Sprint 5.** Esta task fecha no mesmo dia, porque I4 começa o PBI-33 logo depois. Primeiro leve as regras deste documento para a reunião, registre a resposta a cada uma e corrija as tasks afetadas. Depois confirme o nome e a data da entrega e os recessos. Em seguida cadastre a iteração, os PBIs, as tasks e as dependências no Azure DevOps. Por fim, registre a capacidade e o carry-over da Sprint 4 em docs/sprint5/ata-planning-sprint5.md.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
