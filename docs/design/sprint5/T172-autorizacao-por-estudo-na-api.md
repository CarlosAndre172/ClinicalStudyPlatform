# T172 · Autorização por estudo na API

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 4h · **Prazo:** Qui 17/12  
> **Depende de:** T171  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar o componente que responde qual é o papel da conta em um estudo e aplica a regra de 404 e 403 sem lógica nos controllers, e documentar a matriz papel × operação que as demais tasks da Sprint seguem.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `SecurityConfig` valida o JWT e cria a authority `ROLE_<perfil>` a partir da claim `role`; `@PreAuthorize` com `Permissoes.*` é a **camada 1** (perfil global) e continua como está (ajuste 5).
- `AcessoParticipante` já resolve o `Usuario → Candidato → Participacao` e devolve 404 para o que não é da conta; a mesma ideia vale aqui para o estudo.
- `TokenService` emite `sub` e `role`. **O token não muda**: o vínculo é consultado no banco a cada requisição, e um vínculo removido vale na hora.
- Um `@PreAuthorize` com SpEL embrulha exceções em `IllegalArgumentException`; por isso o 404 não sai da expressão. O componente é chamado no corpo do método (T173) e lança as exceções que o `ApiExceptionHandler` já traduz.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/security/AutorizacaoPorEstudo.java` | Criar | Componente: `papelDe`, `exigir`, `estudoDe...`, `estudosLegiveis`, `temVinculoDeParticipante` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/security/Operacao.java` | Criar | Enum das operações da matriz |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/PapelNoEstudo.java` | Criar | `ADMINISTRADOR`, `COORDENADOR`, `PESQUISADOR`, `PARTICIPANTE`, `NENHUM` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/security/AcessoNegadoException.java` | Criar | 403 `ACESSO_NEGADO` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/ApiExceptionHandler.java` | Alterar | Traduz `AcessoNegadoException` no formato único |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/security/Permissoes.java` | Alterar | `PARTICIPANTE` combina perfil e vínculo; `DECISAO_REAGENDAMENTO`; `ADMINISTRACAO` |
| `docs/sprint5/matriz-de-permissoes.md` | Criar | Matriz papel × operação e a resposta de cada caso |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AutorizacaoPorEstudoTest.java` | Criar | Matriz completa, com banco |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T172-NN`) precisam estar atendidos para a task ser concluída.

### Componente
- **RQ-T172-01** `AutorizacaoPorEstudo.papelDe(estudoId)` devolve o `PapelNoEstudo` da conta do `SecurityContext`: `ADMINISTRADOR` e `COORDENADOR` pelo perfil global; `PESQUISADOR` e `PARTICIPANTE` pelo vínculo em `vinculos_estudo`; `NENHUM` caso contrário.
- **RQ-T172-02** `exigir(estudoId, operacao)` aplica a matriz: sem papel de leitura, `RecursoNaoEncontradoException` (404, mesma mensagem de estudo inexistente, para não revelar que existe); com leitura e sem escrita, `AcessoNegadoException` (403).
- **RQ-T172-03** A consulta do vínculo é uma só por chamada (`existsBy`/projeção do papel), sem carregar entidades.
- **RQ-T172-04** Métodos `estudoDe...(filhoId)` para participação, candidato, visita agendada, solicitação, visita prevista, atividade e critério, cada um por **uma consulta de projeção** que devolve o `estudoId`; filho inexistente dá 404.
- **RQ-T172-05** `estudosLegiveis()` devolve o conjunto de ids para filtrar listagens (`null` para o coordenador, que lê todos).
- **RQ-T172-06** `temVinculoDeParticipante()` responde pelo banco e serve ao `Permissoes.PARTICIPANTE`.

### Token e perfis
- **RQ-T172-07** O perfil global continua na claim `role`. Não acrescentar vínculos ao JWT.
- **RQ-T172-08** `Permissoes.PARTICIPANTE` vira `hasRole('PARTICIPANTE') or @autorizacaoPorEstudo.temVinculoDeParticipante()` (ajuste 6); `Permissoes.DECISAO_REAGENDAMENTO` e `Permissoes.ADMINISTRACAO` entram para os usos da T174 e T185.

### Matriz
- **RQ-T172-09** Documentar em `docs/sprint5/matriz-de-permissoes.md` a matriz **papel × operação**, com a resposta de cada célula (200, 403 ou 404) e a camada que responde; incluir a conta de dois papéis e os endpoints `/api/me/**`.
- **RQ-T172-10** Listar as operações de cada `Operacao` (seção 3.2 das convenções) para a T173 saber em qual cada endpoint cai, e marcar o que o PBI-35 (decisão) e o PBI-41 (lista de espera) acrescentam.

## 5. Contrato, regras e códigos de erro

Seção 3 das convenções (papéis e camadas) e ajustes 5 e 6. Sem operação nova; o `ErroResponse` já cobre 403 e 404.

## 6. Testes

`AutorizacaoPorEstudoTest` com banco (H2 e PostgreSQL no CI): coordenador lê qualquer estudo; pesquisador com vínculo lê e escreve planejamento; pesquisador sem vínculo recebe 404 em leitura **e** escrita; pesquisador não escreve recrutamento (403); coordenador não escreve planejamento (403); a conta de dois papéis é pesquisadora em A e **sem acesso** em B pela API de estudos; vínculo removido deixa de valer na requisição seguinte, com o mesmo token. Teste unitário dos `estudoDe...` para filho inexistente.

## 7. Critérios de aceite

- [ ] O componente responde o papel e aplica 404/403 sem lógica nos controllers.
- [ ] Remover o vínculo vale na requisição seguinte, sem renovar o token.
- [ ] A matriz está no repositório e cobre todas as operações da Sprint.

## 8. Cuidados e fora de escopo

- Não colocar a regra em SpEL nem em filtro: o 404 precisa vir do código, com a mensagem igual à de estudo inexistente.
- Não cachear o papel: o requisito é valer na hora.
- Aplicar o componente nos endpoints é a T173; aqui só o componente e a matriz.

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

> **T172 · Autorização por estudo na API.** Primeiro escreva um componente de acesso por estudo, sem lógica nos controllers, que responde se a conta atual é pesquisadora, participante, coordenadora ou administradora para aquele estudo. Depois defina a resposta: 404 para estudo que a pessoa não pode ver e 403 para estudo visível sem permissão de escrita. Em seguida revise o token: o perfil global continua na claim, e o papel por estudo é consultado no banco a cada requisição, para um vínculo removido valer na hora. Por fim, documente a matriz papel × operação em docs/sprint5/matriz-de-permissoes.md.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
