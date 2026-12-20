# T245 · README da entrega e processo de desenvolvimento

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 5h · **Prazo:** Seg 15/02  
> **Depende de:** T244  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar `releases/release3/README.md` com objetivo, situação de cada requisito, funcionalidades, arquitetura, testes, cobertura e problemas conhecidos, e escrever o processo da Sprint: backlog, papéis, contribuição de cada integrante, burndown com análise e retrospectiva.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `releases/release2/README.md` é o modelo (seções 1 Objetivo e sprints, 2 Situação dos requisitos, e as demais); `docs/sprint4/processo-de-desenvolvimento-sprint4.md` é o modelo do processo.
- Insumos: `docs/testes/release3.md` e `problemas-conhecidos-release3.md` (T239 e T240), `burndown-final.png` e `burndown-analise.md` (T242), diagramas (T243) e README (T244).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `releases/release3/README.md` | Criar | README da entrega |
| `docs/sprint5/processo-de-desenvolvimento-sprint5.md` | Criar | Processo da Sprint |
| `docs/sprint5/burndown-final.png` | Conferir | Imagem usada no processo |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T245-NN`) precisam estar atendidos para a task ser concluída.

### README da entrega
- **RQ-T245-01** Seções: **1 Objetivo e sprints** (Release 3 = Sprint 5, 15/12/2026 a 16/02/2027, requisitos RF23 a RF31 mantendo RF01 a RF22, tag `release3`, como subir); **2 Situação dos requisitos** (tabela RF23 a RF31: requisito, situação `Concluído`/`Parcial`/`Não entregue`, observação com PBI e evidência); **3 Funcionalidades** (por requisito, com capturas); **4 Arquitetura** (links para os diagramas da T243); **5 Testes** (resumo e link para `docs/testes/release3.md`); **6 Cobertura** (números reais); **7 Problemas conhecidos** (link e resumo); **8 Como executar e dados de demonstração**.
- **RQ-T245-02** As situações são **honestas**: o que não foi validado aparece como tal (como o `release2` fez com o RF13 e o fluxo mobile).

### Processo da Sprint
- **RQ-T245-03** `processo-de-desenvolvimento-sprint5.md`: **backlog** (11 PBIs, 77 tasks, 264 h, ordem e dependências); **papéis** (PO, Scrum Master, desenvolvedores I1 a I7, quem foi dono de cada PBI); **contribuição de cada integrante** (PBIs e tasks, Pull Requests, horas, revisões — com os números do Azure/Git); **burndown com análise** (imagem da T242, ritmo, picos, atrasos); **retrospectiva** (o que foi bem, o que melhorar, ações com dono e prazo).
- **RQ-T245-04** A retrospectiva é feita na reunião de **16/02**; o texto é preenchido com o que foi dito, e o documento é completado **antes da tag** só com as seções que não dependem dela (o restante é anexado no mesmo dia).

### Consistência
- **RQ-T245-05** Números e situações iguais em `README.md`, `releases/release3/README.md`, `docs/testes/release3.md` e no processo; links relativos válidos; o README da entrega **não** promete o que não está na `main`.

## 5. Contrato, regras e códigos de erro

Estrutura de `releases/release2/README.md` e do processo da Sprint 4.

## 6. Testes

Verificação de links; conferência cruzada de números com os relatórios de teste e com o Azure.

## 7. Critérios de aceite

- [ ] O README da entrega tem todas as seções pedidas.
- [ ] O processo da Sprint tem backlog, papéis, contribuições, burndown com análise e retrospectiva.

## 8. Cuidados e fora de escopo

- Contribuição de cada integrante com dados verificáveis, sem adjetivos.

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

> **T245 · README da entrega e processo de desenvolvimento.** Primeiro crie releases/release3/README.md com objetivo, situação de cada requisito, funcionalidades, arquitetura, testes, cobertura e problemas conhecidos. Depois escreva o processo da Sprint: backlog, papéis, contribuição de cada integrante, burndown com análise e retrospectiva.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
