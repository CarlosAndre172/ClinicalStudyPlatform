# T176 · Testes de isolamento entre estudos

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 4h · **Prazo:** Qua 23/12  
> **Depende de:** T173, T175  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Provar o isolamento entre estudos: o papel em um estudo não vale em outro e o participante só lê os próprios dados, com PostgreSQL real, e rodar a regressão das Sprints anteriores ajustando o que presumia perfil único.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `PermissaoAcessoIntegrationTest`, `MeIsolamentoEndpointTest` e `SolicitacaoIsolamentoEndpointTest` são o modelo; `CenarioRecrutamento`, `CenarioSolicitacao` e `TokenDeTeste` montam estudos, participantes e tokens.
- O job `Backend (testes no PostgreSQL)` roda a suíte no PostgreSQL do CI; os testes de concorrência rodam sem `@Transactional`.
- A lista de endpoints do Pull Request da T173 é a conferência.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/IsolamentoEntreEstudosTest.java` | Criar | Um teste parametrizado por endpoint da T173 |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/support/CenarioPapeisPorEstudo.java` | Criar | Conta de dois papéis, Estudos A e B |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/support/TokenDeTeste.java` | Alterar | Token da conta de dois papéis |
| `web/ClinicalStudyPB/src/routes/router.test.tsx` | Criar | Rotas por papel |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/EstudoDetalhePage.test.tsx` | Alterar | Abas por papel |
| `mobile/ClinicalStudyPB/src/contexts/__tests__/sessao.test.tsx` | Alterar | Login com vínculo |
| `docs/testes/testes-t176.md` | Criar | Matriz de isolamento e resultado da regressão |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T176-NN`) precisam estar atendidos para a task ser concluída.

### Cenário
- **RQ-T176-01** Montar no `CenarioPapeisPorEstudo`: a conta pesquisadora **P** vinculada como PESQUISADOR ao Estudo A e como PARTICIPANTE (com participação, visitas e resultado) ao Estudo B; um segundo participante **Q** no B; um pesquisador **R** só do B; o coordenador.

### Isolamento
- **RQ-T176-02** Para **cada endpoint** da lista da T173: P (papel de pesquisador no A) recebe 404 ao pedir o mesmo recurso do **B**; R não enxerga o A; escrita no outro estudo dá 404 e **não grava**.
- **RQ-T176-03** P como participante só lê as próprias participações em `/api/me/**` e não lê as de Q (404); P **não** lê nada do B pela API de estudos (404).
- **RQ-T176-04** O papel de participante não dá permissão de escrita nem de leitura de recrutamento (403/404 conforme a matriz).
- **RQ-T176-05** Vínculo removido ou conta desativada perde o acesso na requisição seguinte com o mesmo token.
- **RQ-T176-06** Coordenador continua lendo e escrevendo recrutamento em ambos; administrador continua sem acesso a estudos.

### Componentes
- **RQ-T176-07** Testes de componente da web (menu, rotas e abas por papel, "Sem acesso") e do app (login da conta de dois papéis; recusa sem vínculo).

### Regressão
- **RQ-T176-08** Rodar a suíte inteira das Sprints 1 a 4 (backend, web, app) e ajustar os testes que presumiam perfil único; cada ajuste é registrado em `docs/testes/testes-t176.md` com o motivo.
- **RQ-T176-09** Resultado no PostgreSQL do CI anexado ao Pull Request.

## 5. Contrato, regras e códigos de erro

Seção 3 das convenções e `docs/sprint5/matriz-de-permissoes.md`.

## 6. Testes

Os próprios requisitos acima. `./mvnw verify`, `npm test` na web e no app; o job do PostgreSQL deve passar. Cobertura de `AutorizacaoPorEstudo` registrada (alvo: 100% das linhas).

## 7. Critérios de aceite

- [ ] Todo endpoint da lista da T173 tem teste de isolamento.
- [ ] Regressão das Sprints anteriores verde, com os ajustes registrados.

## 8. Cuidados e fora de escopo

- Escrever os testes junto com o código da T173, não depois.
- Testar também o **não gravou**: consultar o banco depois do 404 de escrita.
- Dados únicos por teste; limpeza no `@AfterEach` nos testes sem `@Transactional`.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF31** (interface Web/Mobile; requisitos relacionados: RF01, RF02, RF03, RF17): “Permitir que uma mesma conta atue como pesquisador em um estudo e participante em outro, com permissões específicas para cada vínculo.”

### 9.2 Critério de aceite do PBI (planejamento)

> a mesma conta é pesquisadora no Estudo A e participante no Estudo B; o papel em um estudo não dá permissão em outro; como participante, a pessoa vê só os próprios dados; as restrições valem na API; a mesma credencial entra na web e no app; contas e vínculos existentes são preservados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 1 | RF31: o papel passa a ser por estudo (vínculo conta + estudo + papel: PESQUISADOR ou PARTICIPANTE). ADMINISTRADOR e COORDENADOR continuam perfis globais da conta. Uma conta não tem os dois papéis no mesmo estudo. O administrador cria o vínculo de pesquisador; o coordenador continua vinculando a conta ao participante | T171 a T177 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T176 · Testes de isolamento entre estudos.** Escreva os testes junto com o código. Primeiro monte o cenário com a mesma conta pesquisadora no Estudo A e participante no Estudo B. Depois teste, para cada endpoint da T173, que o papel em A não libera nada em B e que o participante não lê dados de outra pessoa, com PostgreSQL real. Em seguida escreva os testes de componente da web e do app para menus e rotas. Por fim, rode a regressão das Sprints anteriores e ajuste os testes que presumiam perfil único.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
