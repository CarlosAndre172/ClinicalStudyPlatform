# T247 · Roteiro, ensaio e apresentação

> **Sprint 5** · PBI-43 · Planning, acompanhamento e entrega  
> **Responsável:** I2 · **Estimativa:** 3h · **Prazo:** Ter 16/02  
> **Depende de:** T246  
> **Situação:** 📋 Entrega fora do código (especificada neste documento)

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Montar o roteiro de apresentação (conta com dois papéis; agenda com conflito; pedido e decisão de reagendamento; retirada no app; avaliação numérica, correção e versão; lista de espera; painel e relatório filtrados; testes e Swagger), ensaiar com o time (cada dono apresenta o seu PBI) e deixar o ambiente pronto com os dados da T234.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Task de **processo**, para a terça 16/02/2027 (Sprint Review, apresentação e Retrospectiva). Na Sprint 4 o roteiro foi `docs/sprint4/roteiro-apresentacao-release2.md`.
- Os dados vêm da demonstração consolidada (T234): conta `demo.doispapeis`, estudos "Papéis por estudo A/B", "Duração e conflito", "Retirada imediata", "Avaliações numéricas", "Filtros do acompanhamento", "Lista de espera".

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/sprint5/roteiro-apresentacao-release3.md` | Criar | Roteiro com tempos, donos e dados |
| `docs/sprint5/ensaio-release3.md` | Criar | Registro do ensaio |
| `README.md` | Conferir | Contas usadas na apresentação |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T247-NN`) precisam estar atendidos para a task ser concluída.

### Roteiro
- **RQ-T247-01** Sequência (com tempo, dono do PBI, conta e estudo de cada passo): **1** entrar com a **conta de dois papéis** (pesquisador num estudo, participante no outro); **2** **agenda com conflito** (agendar sobreposto → `CONFLITO_DE_HORARIO`); **3** **pedido e decisão de reagendamento** (app → pesquisador decide, histórico de horários); **4** **retirada no app** (imediata, visitas canceladas, ficha na web); **5** **avaliação numérica, correção e versão** (valor fora do limite, correção com justificativa e histórico, versão 2 e resultado antigo); **6** **lista de espera** (estudo lotado, entrada, inclusão na ordem); **7** **painel e relatório filtrados** (mesmo total, impressão); **8** **testes e Swagger** (cobertura, CI verde, operações novas, matriz de permissões).
- **RQ-T247-02** Para cada passo: pré-condição dos dados, o que clicar, o que dizer, o resultado esperado e **plano B** (captura ou vídeo) se algo falhar; tempo total dentro do limite da apresentação.

### Ensaio
- **RQ-T247-03** Ensaiar **com o time inteiro**, cada dono apresentando o seu PBI, **pelo menos uma vez completa** e cronometrada, em ambiente igual ao da apresentação; registrar em `ensaio-release3.md` o que travou, o que mudou e quem cobre quem (substituição se faltar alguém).

### Ambiente pronto
- **RQ-T247-04** Na véspera e na manhã da apresentação: subir o ambiente do **clone limpo da tag `release3`** com `docker compose`, perfil `demo`, **dados da T234**; conferir cada conta do roteiro, abrir o Swagger, o app no emulador/dispositivo e os relatórios; deixar abas e janelas prontas; **cópia de segurança** do estado (backup do banco) para refazer a demonstração se necessário.
- **RQ-T247-05** Internet, energia, resolução e áudio verificados; versão do app e do backend conferidas com a tag.

## 5. Contrato, regras e códigos de erro

Planejamento (cerimônias de 16/02); dados da T234.

## 6. Testes

Sem código. O ensaio completo e a conferência do ambiente são a verificação.

## 7. Critérios de aceite

- [ ] O roteiro cobre os oito pontos pedidos, com dono e plano B.
- [ ] O time ensaiou, cada dono apresentando o seu PBI.
- [ ] O ambiente está pronto com os dados da T234.

## 8. Cuidados e fora de escopo

- Demonstrar a partir da tag, não de uma branch de trabalho.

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

> **T247 · Roteiro, ensaio e apresentação.** Primeiro monte o roteiro: conta com dois papéis; agenda com conflito; pedido e decisão de reagendamento; retirada no app; avaliação numérica, correção e versão; lista de espera; painel e relatório filtrados; testes e Swagger. Depois ensaie com o time, cada dono apresentando o seu PBI. Por fim, deixe o ambiente pronto com os dados da T234.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
