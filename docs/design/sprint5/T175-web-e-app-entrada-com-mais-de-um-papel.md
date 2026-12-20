# T175 · Web e app: entrada com mais de um papel

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 5h · **Prazo:** Ter 22/12  
> **Depende de:** T173, T174  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Fazer o login e `GET /api/auth/me` devolverem o perfil global e os vínculos, e ajustar a web e o app para liberar rotas, menus, abas e o próprio login pelo papel — a mesma credencial entra nos dois.

## 2. Contexto: o que já existe e deve ser reaproveitado

- A web decide menu e rotas por perfil (`routes/navegacao.ts`, `RotaProtegida`) e abas por perfil (`pages/estudos/detalhe/abas.ts`, `perfisDaAba`). `SessaoProvider` guarda o `UsuarioSessao` (`id`, `nome`, `email`, `perfil`).
- O app recusa quem não é PARTICIPANTE em `contexts/sessao.tsx` (`MSG_PERFIL_NAO_PARTICIPANTE`, `CODIGO_PERFIL_NAO_PARTICIPANTE`) e no `login-perfil-recusado.yaml` do Maestro.
- `AuthService.autenticar` e `AuthController.usuarioAutenticado` devolvem `LoginResponse` e `UsuarioResponse`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/LoginResponse.java` | Alterar | `perfil` e `vinculos` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/MinhaSessaoResponse.java` | Criar | Usuário + vínculos |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VinculoDaSessao.java` | Criar | `{estudoId, estudoTitulo, papel}` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/AuthController.java` | Alterar | `/me` devolve `MinhaSessaoResponse` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AuthService.java` | Alterar | Monta os vínculos |
| `web/ClinicalStudyPB/src/types/usuario.ts` | Alterar | `VinculoDaSessao`, `UsuarioSessao.vinculos` |
| `web/ClinicalStudyPB/src/contexts/papeis.ts` | Criar | `papelNoEstudo`, `podeNoEstudo` |
| `web/ClinicalStudyPB/src/routes/navegacao.ts` | Alterar | Menu pelo perfil e pelos vínculos |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas.ts` | Alterar | Abas pelo papel no estudo aberto |
| `web/ClinicalStudyPB/src/routes/router.tsx` | Alterar | Guards por papel no estudo |
| `mobile/ClinicalStudyPB/src/contexts/sessao.tsx` | Alterar | Aceita perfil PARTICIPANTE **ou** vínculo PARTICIPANTE |
| `mobile/ClinicalStudyPB/src/api/erro.ts` | Alterar | Mensagem de conta sem acesso ao app |
| `mobile/ClinicalStudyPB/.maestro/login-perfil-recusado.yaml` | Alterar | Conta sem vínculo de participante |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AuthenticationIntegrationTest.java` | Alterar | `perfil` e `vinculos` |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T175-NN`) precisam estar atendidos para a task ser concluída.

### Backend
- **RQ-T175-01** `POST /api/auth/login` devolve `token`, `tipo`, `perfil` e `vinculos`; `GET /api/auth/me` devolve `MinhaSessaoResponse` (campos de `UsuarioResponse` mais `vinculos`). Contas sem vínculo devolvem `vinculos: []`.
- **RQ-T175-02** `vinculos` traz `estudoId`, `estudoTitulo` e `papel`, ordenados por título; conta administradora ou coordenadora sempre `[]` (o papel delas é global).
- **RQ-T175-03** Os campos novos entram nos YAMLs e nos testes de contrato (`schema.d.ts` regenerado na web e no app).

### Web
- **RQ-T175-04** A sessão guarda os vínculos; um helper `papelNoEstudo(sessao, estudoId)` e `podeNoEstudo(sessao, estudoId, aba)` decidem por papel.
- **RQ-T175-05** Menu e rotas gerais continuam pelo perfil (`Estudos` para pesquisador e coordenador). O pesquisador vê **só os estudos que a API devolve** (T173).
- **RQ-T175-06** No detalhe do estudo, abas e guards usam o papel **no estudo aberto**: pesquisador do estudo vê as abas do pesquisador; o coordenador, as dele; estudo sem papel de leitura cai na página "Sem acesso" (`AcessoNegadoPage`), nunca na lista de abas.
- **RQ-T175-07** A web **não** abre a visão do participante: quando a conta tem vínculo PARTICIPANTE no estudo, mostrar uma nota "No Estudo B você participa pelo aplicativo".

### App
- **RQ-T175-08** O login do app aceita a conta com perfil PARTICIPANTE **ou** com ao menos um vínculo PARTICIPANTE; só recusa quem não tem nenhum dos dois, com mensagem clara ("Esta conta não participa de nenhum estudo. Peça ao coordenador para vinculá-la.").
- **RQ-T175-09** Conta de dois papéis entra no app e vê só as participações dela (Estudo B), sem nada do Estudo A.
- **RQ-T175-10** `login-perfil-recusado.yaml` passa a usar uma conta **sem** vínculo de participante (administrador ou coordenador).

## 5. Contrato, regras e códigos de erro

Seção 4.1 das convenções (`LoginResponse`, `MinhaSessaoResponse`, `VinculoDaSessao`); ajustes 6 e 9. Campos novos documentados no YAML onde `LoginResponse` está.

## 6. Testes

Backend: login e `/me` para administrador, coordenador, pesquisador com dois vínculos, participante e conta sem vínculos. Web (Vitest): menu, rotas e abas por papel, conta sem acesso ao estudo aberto, nota do participante. App (Jest): login da conta de dois papéis, recusa da conta sem vínculo e mensagem. A bateria entre estudos é a T176.

## 7. Critérios de aceite

- [ ] Login e `/me` devolvem perfil e vínculos.
- [ ] A mesma credencial entra na web (como pesquisadora) e no app (como participante).
- [ ] A mensagem de conta sem acesso à interface é clara nas duas.

## 8. Cuidados e fora de escopo

- Não derrubar o login do participante comum: o perfil PARTICIPANTE continua aceito mesmo sem vínculos listados (conta recém-criada, antes de ser vinculada).
- A decisão de segurança é da API; o front só esconde o que a API já recusa.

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

> **T175 · Web e app: entrada com mais de um papel.** Primeiro faça o login e o GET /api/auth/me devolverem o perfil global e os vínculos da conta. Depois ajuste a web para liberar rotas, menus e abas pelo papel no estudo aberto, em vez do perfil da conta. Em seguida ajuste o app, que hoje recusa quem não tem o perfil PARTICIPANTE, para aceitar qualquer conta com pelo menos um vínculo de participante. Por fim, mostre uma mensagem clara quando a conta não tiver acesso àquela interface.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
