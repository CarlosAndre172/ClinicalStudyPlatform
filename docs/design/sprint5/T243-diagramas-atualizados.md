# T243 · Diagramas atualizados

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 3h · **Prazo:** Seg 15/02  
> **Depende de:** T240  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Atualizar os diagramas: casos de uso (RF01 a RF31) e modelo de domínio com vínculos, histórico de horários, versões, correções e lista de espera; desenhar em Mermaid as sequências de decisão de reagendamento, retirada imediata e correção de resultado; atualizar a arquitetura e conferir a renderização no GitHub.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `docs/diagramas/`: `casos-de-uso.md`, `dominio.md`, `arquitetura.md` e as sequências da Sprint 4 (`sequencia-pedido-reagendamento.md`, `sequencia-retirada-voluntaria.md`, entre outras), todos em Mermaid.
- As entidades e os fluxos novos estão descritos nas convenções (seções 4, 5, 6 e 7).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/diagramas/casos-de-uso.md` | Alterar | RF01 a RF31 |
| `docs/diagramas/dominio.md` | Alterar | Entidades novas e relações |
| `docs/diagramas/arquitetura.md` | Alterar | `AutorizacaoPorEstudo`, filtros, serviços novos |
| `docs/diagramas/sequencia-decisao-reagendamento.md` | Criar | Pedido, verificação de conflito, decisão e histórico |
| `docs/diagramas/sequencia-retirada-imediata.md` | Criar | Retirada efetivada pelo participante |
| `docs/diagramas/sequencia-correcao-resultado.md` | Criar | Correção com justificativa e histórico |
| `docs/diagramas/sequencia-pedido-reagendamento.md` | Alterar | Aponta para a decisão pelo pesquisador |
| `docs/diagramas/sequencia-retirada-voluntaria.md` | Alterar | Aponta para a retirada imediata |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T243-NN`) precisam estar atendidos para a task ser concluída.

### Casos de uso e domínio
- **RQ-T243-01** `casos-de-uso.md` cobre **RF01 a RF31** (RF23 a RF31 novos, com os atores: administrador, coordenador, pesquisador, participante), com a regra "papel por estudo" visível (pesquisador do estudo × coordenador).
- **RQ-T243-02** `dominio.md` ganha `VinculoEstudo`, `HistoricoHorarioVisita`, `DefinicaoAvaliacao`, `VersaoDefinicaoAvaliacao`, `CorrecaoResultado` e `EntradaListaEspera`, os campos novos (`duracaoMinutos` em visita prevista e agendada, `versaoDefinicao` em resultado), a situação `EM_ESPERA` e as relações com cardinalidade, **iguais às migrations** (nomes de tabela e colunas conferidos).

### Sequências (Mermaid)
- **RQ-T243-03** **Decisão de reagendamento:** participante pede → pesquisador consulta conflito (`.../conflitos`) → aprova (`atendimento`) ou recusa → serviço bloqueia conta, participação, visita e pedido → grava histórico de horários → resposta ao app; inclui o ramo `CONFLITO_DE_HORARIO`.
- **RQ-T243-04** **Retirada imediata:** participante confirma → serviço valida → `RetiradaService` cancela visitas futuras, encerra pedidos, marca `RETIRADO` → resposta `MinhaRetiradaResponse`; inclui os ramos de erro e do pedido legado.
- **RQ-T243-05** **Correção de resultado:** pesquisador corrige → valida pela versão do resultado → bloqueia o resultado → grava valor atual e `CorrecaoResultado` na mesma transação → histórico.
- **RQ-T243-06** Cada diagrama tem título, legenda e **link** para o requisito e para o código (classes e endpoints).

### Arquitetura e conferência
- **RQ-T243-07** `arquitetura.md` inclui a **autorização em duas camadas** (perfil global e papel por estudo), o objeto de filtro compartilhado, os serviços novos, as migrations e o fluxo do app × web × API.
- **RQ-T243-08** **Conferir no GitHub** que todos os diagramas renderizam (abrir cada arquivo na `develop` ou no branch do Pull Request, sem erro de sintaxe Mermaid) e registrar no Pull Request.

## 5. Contrato, regras e códigos de erro

Seções 4 a 7 das convenções; ajustes 5, 13, 15, 20, 22.

## 6. Testes

Conferência visual no GitHub; verificação de que os nomes de tabelas, colunas e endpoints dos diagramas existem no código.

## 7. Critérios de aceite

- [ ] Casos de uso (RF01 a RF31) e domínio atualizados com as entidades novas.
- [ ] As três sequências novas estão desenhadas em Mermaid.
- [ ] A arquitetura está atualizada e os diagramas renderizam no GitHub.

## 8. Cuidados e fora de escopo

- Diagrama que contradiz o código é pior que nenhum: conferir nomes reais.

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

> **T243 · Diagramas atualizados.** Primeiro atualize casos de uso (RF01 a RF31) e o modelo de domínio com vínculos, histórico de horários, versões, correções e lista de espera. Depois desenhe em Mermaid as sequências de decisão de reagendamento, retirada imediata e correção de resultado. Por fim, atualize a arquitetura e confira no GitHub.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
