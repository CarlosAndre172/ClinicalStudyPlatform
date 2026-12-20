# T244 · README principal

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 3h · **Prazo:** Seg 15/02  
> **Depende de:** T243  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Atualizar o README principal com as seções de RF23 a RF31 e as capturas de cada dono, revisar instalação, contas de demonstração e testes e conferir os links.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `README.md` tem as seções por requisito (com regras, erros e capturas), a instalação por Docker, a tabela de contas de demonstração (T234) e a lista de specs E2E.
- Cada dono de PBI já acrescentou a sua seção de RF e as capturas em `docs/imagens/sprint5/` (T177, T184, T191, T198, T205, T212, T219, T226, T233); aqui se **consolida e revisa**.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `README.md` | Alterar | Seções RF23 a RF31, instalação, contas, testes |
| `docs/imagens/sprint5/` | Conferir | Capturas referenciadas existem |
| `docs/sprint5/links-readme.md` | Criar | Resultado da conferência de links (opcional) |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T244-NN`) precisam estar atendidos para a task ser concluída.

### Seções RF23 a RF31
- **RQ-T244-01** Uma seção por requisito, na ordem **RF23 … RF31**, no mesmo molde das anteriores: objetivo, regras principais, erros, endpoints (links para o Swagger) e **as capturas do dono** (`docs/imagens/sprint5/rfNN-*.png`), com texto alternativo.
- **RQ-T244-02** Estado de cada requisito (`Concluído` / `Parcial` com motivo) igual ao de `releases/release3/README.md` (T245) e ao de `docs/testes/release3.md`.

### Instalação, contas e testes
- **RQ-T244-03** Rever **do zero**, junto com o resultado do clone limpo (T238): pré-requisitos, `docker compose up --build -d --wait`, variáveis, URLs (web, Swagger, app), perfil `demo`.
- **RQ-T244-04** A **tabela de contas de demonstração** atualizada (T234), incluindo a conta com dois papéis e o estudo de cada uma.
- **RQ-T244-05** Seção de testes: como rodar backend (`./mvnw verify`), web (`npm test`, `npm run test:e2e`) e app (Jest e Maestro), com a lista dos specs novos e da cobertura.

### Links
- **RQ-T244-06** Conferir **todos os links** do README (internos, âncoras, imagens, Swagger, Release): rodar uma verificação de links (por exemplo `markdown-link-check`) e abrir os principais manualmente; corrigir os quebrados e registrar o resultado.

## 5. Contrato, regras e códigos de erro

Estrutura do README da Sprint 4; DoD da seção 13 das convenções.

## 6. Testes

Verificação de links; leitura completa do README por alguém que não o escreveu.

## 7. Critérios de aceite

- [ ] Seções RF23 a RF31 atualizadas, com as capturas de cada dono.
- [ ] Instalação, contas de demonstração e testes revisados.
- [ ] Todos os links conferidos.

## 8. Cuidados e fora de escopo

- Não afirmar no README o que os testes não comprovam.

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

> **T244 · README principal.** Primeiro atualize as seções com RF23 a RF31 e as capturas de cada dono. Depois revise instalação, contas de demonstração e testes. Por fim, confira os links.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
