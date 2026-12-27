# Matriz de permissões por estudo (RF31)

> Sprint 5 · PBI-33 · T172. Contrato da T173 (aplicação nos endpoints) e da T238 (cobertura de permissões).
> Fontes: [convenções da Sprint 5](../design/sprint5/00-convencoes-e-contrato-compartilhado.md), seção 3 e ajustes 5 e 6;
> [T172](../design/sprint5/T172-autorizacao-por-estudo-na-api.md). Código: `security/AutorizacaoPorEstudo.java`,
> `security/Operacao.java`, `security/Permissoes.java`.

## 1. As duas camadas

| Camada | Onde | O que confere | Resposta |
|---|---|---|---|
| 1 · perfil global | `@PreAuthorize(Permissoes.*)` no controller (como na Sprint 4) | a claim `role` do token | **403** `ACESSO_NEGADO` ("Acesso negado para o seu perfil") |
| 2 · vínculo no estudo | `autorizacaoPorEstudo.exigir(estudoId, Operacao)` na **primeira linha** do método (T173) | o papel da conta no estudo, consultado no banco a cada requisição | **404** `RECURSO_NAO_ENCONTRADO` ("Estudo não encontrado: {id}", igual ao de estudo inexistente) sem leitura; **403** `ACESSO_NEGADO` ("Acesso negado para o seu papel neste estudo") com leitura e sem a operação |

A camada 1 roda antes. Por isso o administrador e a conta de perfil PARTICIPANTE continuam recebendo 403 em
`/api/estudos/**` mesmo quando o estudo não existe. O token não muda (claims `sub` e `role`): remover um vínculo vale
na requisição seguinte, sem novo login.

## 2. Papel no estudo (`PapelNoEstudo`)

| Papel | Origem |
|---|---|
| `ADMINISTRADOR` | perfil global da conta |
| `COORDENADOR` | perfil global da conta (vale em todos os estudos) |
| `PESQUISADOR` | vínculo `PESQUISADOR` da conta no estudo |
| `PARTICIPANTE` | vínculo `PARTICIPANTE` da conta no estudo |
| `NENHUM` | nenhuma das anteriores |

## 3. Matriz papel × operação

Respostas da camada 2 (a conta já passou pela camada 1 do endpoint).

| Papel no estudo | `LER` | `ESCREVER_PLANEJAMENTO` | `ESCREVER_RECRUTAMENTO` | `ESCREVER_RESULTADOS` | `DECIDIR_REAGENDAMENTO` |
|---|---|---|---|---|---|
| `COORDENADOR` | 200 | 403 | 200 | 403 | 403 |
| `PESQUISADOR` (vínculo) | 200 | 200 | 403 | 200 | 200 |
| `PARTICIPANTE` (vínculo) | 404 | 404 | 404 | 404 | 404 |
| `NENHUM` (inclui estudo inexistente) | 404 | 404 | 404 | 404 | 404 |
| `ADMINISTRADOR` | 403 | 403 | 403 | 403 | 403 |

Na prática, a camada 1 já barra a maior parte das combinações de 403 (por exemplo, o coordenador em
`ESCRITA_PLANEJAMENTO` e o pesquisador em `ESCRITA_RECRUTAMENTO`); a camada 2 repete a regra para não depender de um
único ponto.

### Situações completas (camada 1 + camada 2)

| Conta | Estudo | Leitura | Escrita |
|---|---|---|---|
| Coordenador | qualquer | 200 | recrutamento 200; planejamento, resultados e decisão 403 (camada 1) |
| Pesquisador com vínculo `PESQUISADOR` | o do vínculo | 200 | planejamento, resultados e decisão 200; recrutamento 403 (camada 1) |
| Pesquisador sem vínculo | qualquer outro | **404** (camada 2) | **404** (camada 2) |
| Conta de perfil PARTICIPANTE | qualquer, em `/api/estudos/**` | 403 (camada 1) | 403 (camada 1) |
| Administrador | qualquer, em `/api/estudos/**` | 403 (camada 1) | 403 (camada 1) |
| **Conta de dois papéis** (perfil PESQUISADOR, `PESQUISADOR` em A e `PARTICIPANTE` em B) | A | 200 | como pesquisador de A |
| | B, pela API de estudos | **404** (camada 2: vínculo de participante não lê o estudo) | 404 |
| | B, por `/api/me/**` | 200, só as próprias participações | ações do participante (confirmação, pedidos) |

## 4. `/api/me/**` (app do participante)

- Camada 1: `Permissoes.PARTICIPANTE = "hasRole('PARTICIPANTE') or @autorizacaoPorEstudo.temVinculoDeParticipante()"`
  (ajuste 6). A conta de perfil PARTICIPANTE entra como antes; a conta de outro perfil entra se tiver ao menos um
  vínculo `PARTICIPANTE`.
- Isolamento: `AcessoParticipante` (Sprint 3) resolve conta → candidato → participação; o que não é da conta dá 404.
- Sem vínculo de participante e sem o perfil: 403.

## 5. Listagens

`estudosLegiveis()` devolve os ids que a conta lê: `null` para o coordenador (todos), os estudos com vínculo
`PESQUISADOR` para o pesquisador e vazio para as demais contas. Usado em `GET /api/estudos` e `GET /api/paineis/estudos`
(T173).

## 6. Endpoints por operação (para a T173)

"Estudo por" diz de onde sai o `estudoId` passado ao `exigir`: o próprio caminho ou o método `estudoDe...` do filho.

### `LER` (camada 1 `Permissoes.LEITURA`)

| Endpoint | Estudo por |
|---|---|
| `GET /api/estudos/{id}` | caminho |
| `GET /api/estudos/{estudoId}/agenda`, `.../agenda/participantes` | caminho |
| `GET /api/estudos/{estudoId}/candidatos` | caminho |
| `GET /api/estudos/{estudoId}/criterios` | caminho |
| `GET /api/estudos/{estudoId}/historico-status` | caminho |
| `GET /api/estudos/{estudoId}/painel` | caminho |
| `GET /api/estudos/{estudoId}/participantes`, `.../participantes/vagas` | caminho |
| `GET /api/estudos/{estudoId}/relatorio`, `.../recrutamento.csv`, `.../acompanhamento.csv` | caminho |
| `GET /api/estudos/{estudoId}/solicitacoes`, `.../solicitacoes/pendentes` | caminho |
| `GET /api/estudos/{estudoId}/visitas` | caminho |
| `GET /api/candidatos/{id}`, `GET /api/candidatos/{candidatoId}/avaliacoes`, `.../consentimento` | `estudoDoCandidato` |
| `GET /api/participacoes/{participacaoId}/visitas`, `.../conta`, `.../historico`, `.../retirada` | `estudoDaParticipacao` |
| `GET /api/visitas-agendadas/{visitaAgendadaId}`, `.../resultados` | `estudoDaVisitaAgendada` |
| `GET /api/estudos/{estudoId}/vinculos` (T174) | caminho |
| `GET /api/estudos`, `GET /api/paineis/estudos` | listagem filtrada por `estudosLegiveis()` |

### `ESCREVER_PLANEJAMENTO` (camada 1 `ESCRITA_PLANEJAMENTO`)

| Endpoint | Estudo por |
|---|---|
| `PUT /api/estudos/{id}`, `DELETE /api/estudos/{id}` | caminho |
| `POST /api/estudos/{estudoId}/transicoes` | caminho |
| `POST/PUT/DELETE /api/estudos/{estudoId}/criterios[/{id}]` | caminho (e o critério precisa ser do estudo) |
| `POST/PUT/DELETE /api/estudos/{estudoId}/visitas[/{id}]` | caminho |
| `POST/PUT/DELETE /api/visitas/{visitaId}/acoes[/{id}]` | `estudoDaVisitaPrevista` |

### `ESCREVER_RECRUTAMENTO` (camada 1 `ESCRITA_RECRUTAMENTO`)

| Endpoint | Estudo por |
|---|---|
| `POST /api/estudos/{estudoId}/candidatos` | caminho |
| `POST /api/estudos/{estudoId}/participantes` | caminho |
| `PUT /api/candidatos/{id}`, `POST /api/candidatos/{candidatoId}/avaliacoes`, `.../consentimento` | `estudoDoCandidato` |
| `POST /api/participacoes/{participacaoId}/visitas-agendadas`, `PUT .../conta`, `POST .../retirada` | `estudoDaParticipacao` |
| `GET /api/contas-participante/disponiveis?participacaoId=` (T174; sem o parâmetro, só a camada 1) | `estudoDaParticipacao` |
| `PUT /api/visitas-agendadas/{visitaAgendadaId}`, `POST .../desfecho` | `estudoDaVisitaAgendada` |
| `POST /api/solicitacoes/{solicitacaoId}/atendimento`, `.../recusa`, `.../retirada` | `estudoDaSolicitacao` |
| PBI-41 (T229): `POST/DELETE /api/estudos/{estudoId}/lista-espera...`, `POST .../incluir-proximo` | caminho |

### `ESCREVER_RESULTADOS` (camada 1 `ESCRITA_RESULTADOS`)

| Endpoint | Estudo por |
|---|---|
| `PUT /api/visitas-agendadas/{visitaAgendadaId}/resultados/{acaoId}` | `estudoDaVisitaAgendada` |

### `DECIDIR_REAGENDAMENTO` (camada 1 `DECISAO_REAGENDAMENTO`, entra no PBI-35)

| Endpoint | Estudo por |
|---|---|
| PBI-35 (T185/T187): `POST /api/solicitacoes/{id}/atendimento` e `.../recusa` dos pedidos de reagendamento passam ao pesquisador (ajuste 13) | `estudoDaSolicitacao` |

### Sem estudo (só a camada 1)

| Endpoint | Regra |
|---|---|
| `POST /api/estudos` | perfil PESQUISADOR; o serviço cria o vínculo `PESQUISADOR` do responsável (ajuste 8, T173) |
| `GET /api/contas-participante/disponiveis` | perfil COORDENADOR |
| `/api/usuarios/**`, `/api/usuarios/{usuarioId}/vinculos`, `DELETE /api/vinculos/{vinculoId}` (T174) | `Permissoes.ADMINISTRACAO` |
| `/api/auth/**` | público (login) ou autenticado (`/me`) |

### Conta desativada (T176)

Antes das duas camadas, toda requisição autenticada confere se a conta do token existe e está ativa (`SecurityConfig.somenteContaAtiva`). A conta desativada recebe **401** já na requisição seguinte, com o mesmo token, em qualquer endpoint. O vínculo removido vale do mesmo jeito: a camada 2 lê os vínculos no banco a cada requisição.
