# T246 · Tag release3 e GitHub Release

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 2h · **Prazo:** Ter 16/02  
> **Depende de:** T245  
> **Situação:** 📋 Entrega fora do código (especificada neste documento)

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Confirmar que a `main` está verde e contém o commit candidato da T240 e a documentação, criar a tag anotada `release3` e a GitHub Release com o resumo e o link para o README da entrega, e abrir o link para conferir.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Task de **processo** (ato de entrega). A tag `release2` foi anotada, sobre o commit da `main` com o CI verde; o mesmo vale aqui.
- O commit candidato vem de `docs/sprint5/bastao-pbi-42.md` (T240); depois do congelamento de código só entram correções críticas aprovadas pelo PO.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `Git` | Criar a tag | `release3` anotada sobre o commit candidato |
| `GitHub` | Criar a Release | Resumo e link para `releases/release3/README.md` |
| `releases/release3/README.md` | Conferir | Tag e links finais |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T246-NN`) precisam estar atendidos para a task ser concluída.

### Antes da tag
- **RQ-T246-01** Confirmar: **(1)** a `main` está com o **CI verde** no último commit; **(2)** a `main` **contém** o commit candidato da T240 e **toda** a documentação (README, `releases/release3/README.md`, `docs/testes/release3.md`, diagramas, processo); **(3)** nenhum Pull Request de funcionalidade aberto para a Release; **(4)** o PO autorizou a tag.

### Tag e Release
- **RQ-T246-02** Criar a **tag anotada** `release3` no commit candidato (`git tag -a release3 -m "Release 3 — ..."` e `git push origin release3`); **a tag não é movida depois de publicada** (uma correção gera outra tag, `release3-1`, e registro).
- **RQ-T246-03** Criar a **GitHub Release** `release3` apontando para a tag, com o **resumo** (objetivo, RF23 a RF31 e a situação de cada um, destaques, problemas conhecidos, como executar) e o **link** para `releases/release3/README.md`; marcar como release (não rascunho, não pré-lançamento).

### Conferência
- **RQ-T246-04** Abrir a página da Release e a tag: o commit é o esperado, o link do README abre o documento certo na tag e a Release aparece como a mais recente; registrar o link no README da entrega e no `bastao-pbi-42.md`.

## 5. Contrato, regras e códigos de erro

Premissa do planejamento: tag e GitHub Release `release3` na entrega (16/02/2027).

## 6. Testes

Sem código. Conferência manual do link e do commit da tag (`git rev-parse release3^{commit}`).

## 7. Critérios de aceite

- [ ] A `main` verde contém o commit candidato e a documentação.
- [ ] A tag anotada `release3` e a GitHub Release foram criadas.
- [ ] O link da Release foi aberto e conferido.

## 8. Cuidados e fora de escopo

- Só o PO ou quem ele indicar autoriza a tag; ninguém força push de tag.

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

> **T246 · Tag release3 e GitHub Release.** Primeiro confirme que a main está verde e contém o commit candidato da T240 e a documentação. Depois crie a tag anotada release3 e a GitHub Release com o resumo e o link para o README da entrega. Por fim, abra o link e confira.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
