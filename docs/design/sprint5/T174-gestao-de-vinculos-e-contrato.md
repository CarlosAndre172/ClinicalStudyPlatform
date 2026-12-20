# T174 · Gestão de vínculos e contrato

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 5h · **Prazo:** Seg 21/12  
> **Depende de:** T172  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar a gestão de vínculos (listar, criar e remover), o contrato `openapi-sprint5.yaml`, a regra de que o vínculo de participante nasce no vínculo da conta, e a tela de consulta e edição.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `UsuarioController` já é `@PreAuthorize("hasRole('ADMINISTRADOR')")` (RF01). `VinculoContaService.vincular` (coordenador) liga a conta à participação e hoje exige perfil PARTICIPANTE e conta sem outro candidato.
- A tela `UsuariosPage` lista as contas; `AbaResumo` é a ficha do estudo. O administrador não abre estudos (ajuste 7).
- `ContratoOpenApiSprint4Test` precisa mudar para os caminhos novos não o fazerem falhar (seção 2 das convenções).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `docs/api/openapi-sprint5.yaml` | Criar | Operações 1 a 4, DTOs e códigos de erro |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/VinculoController.java` | Criar | Operações 1 a 4 |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VinculoRequest.java` | Criar | `estudoId`, `papel` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VinculoResponse.java` | Criar | Resposta |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/VinculoEstudoService.java` | Criar | Regras do vínculo |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/VinculoContaService.java` | Alterar | Perfil PARTICIPANTE ou PESQUISADOR; unicidade por estudo; cria o vínculo PARTICIPANTE |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/UsuarioRepository.java` | Alterar | Contas disponíveis para o estudo |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint5Test.java` | Criar | Contrato; contagem 4 |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint4Test.java` | Alterar | Regex da Sprint 4 sem os caminhos da Sprint 5 |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VinculoEstudoServiceTest.java` | Criar | Regras |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/VinculoEndpointTest.java` | Criar | Endpoints |
| `web/ClinicalStudyPB/src/api/vinculos.ts` | Criar | Chamadas da API |
| `web/ClinicalStudyPB/src/pages/usuarios/VinculosDoUsuario.tsx` | Criar | Consulta e edição na tela de usuários |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaResumo.tsx` | Alterar | Bloco "Pesquisadores e participantes" (consulta) |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T174-NN`) precisam estar atendidos para a task ser concluída.

### Contrato
- **RQ-T174-01** Descrever em `docs/api/openapi-sprint5.yaml` as operações 1 a 4 (seção 2), `VinculoRequest`, `VinculoResponse` e os códigos de erro; criar o `ContratoOpenApiSprint5Test` e ajustar o regex do da Sprint 4.

### Regras (VinculoEstudoService)
- **RQ-T174-02** **Criar** (administrador): só `PESQUISADOR` (outro papel dá `PAPEL_NAO_GERENCIAVEL`, 409); conta de perfil PESQUISADOR (`PERFIL_INCOMPATIVEL_COM_O_PAPEL`); conta ativa (`CONTA_INATIVA`); sem vínculo da conta no estudo (`VINCULO_DUPLICADO`; se já houver outro papel, `PAPEL_CONFLITANTE_NO_ESTUDO`). Estudo ou conta inexistente: 404.
- **RQ-T174-03** **Remover** (administrador): só vínculo `PESQUISADOR` (o de participante é gerido pela participação: `PAPEL_NAO_GERENCIAVEL`); não remove o **último** pesquisador do estudo (`ULTIMO_PESQUISADOR_DO_ESTUDO`). A checagem do último é feita com o estudo bloqueado, para duas remoções simultâneas não zerarem os pesquisadores.
- **RQ-T174-04** **Vínculo da conta ao participante (coordenador, RF17):** `VinculoContaService.vincular` passa a aceitar conta de perfil `PARTICIPANTE` **ou** `PESQUISADOR` (ajuste 4), recusa conta que já tem o vínculo PESQUISADOR **naquele** estudo (`PAPEL_CONFLITANTE_NO_ESTUDO`) e a unicidade vira por estudo (`existsByUsuarioIdAndEstudoId`); ao gravar a conta no candidato, cria o vínculo `PARTICIPANTE` na mesma transação.
- **RQ-T174-05** `contasDisponiveis` lista contas elegíveis (perfil PARTICIPANTE ou PESQUISADOR, ativas, sem vínculo no estudo da participação).

### Endpoints
- **RQ-T174-06** Operações 1 a 3 com `Permissoes.ADMINISTRACAO`; operação 4 com `Permissoes.LEITURA` e `AutorizacaoPorEstudo.exigir(LER)`.
- **RQ-T174-07** Resposta ordenada por papel e nome. Sem senha nem hash em nenhum campo.

### Telas
- **RQ-T174-08** Em **Usuários**, ação "Vínculos" por conta: lista os vínculos (estudo e papel) e, para conta pesquisadora, permite adicionar (escolhendo o estudo) e remover; erros da API no campo e como mensagem.
- **RQ-T174-09** Na **aba Resumo** do estudo, bloco só de consulta com pesquisadores e participantes vinculados (nomes, sem e-mail do participante); coordenador e pesquisador do estudo veem, sem botões.
- **RQ-T174-10** Mensagens por código em `mensagensVinculo.ts`, no padrão de `mensagensSolicitacao.ts`.

## 5. Contrato, regras e códigos de erro

Operações 1 a 4 da seção 2; erros `VINCULO_DUPLICADO`, `PAPEL_CONFLITANTE_NO_ESTUDO`, `CONTA_INATIVA`, `PERFIL_INCOMPATIVEL_COM_O_PAPEL`, `PAPEL_NAO_GERENCIAVEL` e `ULTIMO_PESQUISADOR_DO_ESTUDO` (seção 5). O `DELETE` devolve 204 sem corpo.

## 6. Testes

Serviço: cada código de erro e o caminho feliz; remoção do último pesquisador, inclusive simultânea (`DisparoSimultaneo`, sem `@Transactional`); vínculo do coordenador cria o vínculo PARTICIPANTE e recusa conta pesquisadora do mesmo estudo. Endpoint: 200/201/204, 400, 401, 403 (coordenador e pesquisador tentando gerir), 404, 409. Contrato e Swagger. Web: lista, adição, remoção, erro e somente leitura do bloco do Resumo.

## 7. Critérios de aceite

- [ ] O administrador cria e remove vínculos de pesquisador e não remove o último de um estudo.
- [ ] O coordenador vincula a conta de dois papéis a um participante e o vínculo PARTICIPANTE nasce junto.
- [ ] Contrato YAML, Swagger e testes de contrato verdes.

## 8. Cuidados e fora de escopo

- O administrador nunca vê dados de recrutamento: a tela de Usuários mostra só título do estudo e papel.
- Não deixar a conta ficar sem nenhum papel por engano ao remover o vínculo de pesquisador: o perfil global continua, o acesso aos estudos é que muda.
- O vínculo PARTICIPANTE **não** é removido por esta API.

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

> **T174 · Gestão de vínculos e contrato.** Primeiro descreva em docs/api/openapi-sprint5.yaml a listagem, a criação e a remoção de vínculos, com os códigos de erro (vínculo duplicado, papel conflitante no mesmo estudo, conta inativa). Depois implemente os endpoints respeitando as permissões de gerenciamento de usuários (RF01). Em seguida crie, na tela de usuários e na ficha do estudo, a consulta e a edição dos vínculos. Por fim, impeça a remoção do último pesquisador de um estudo.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
