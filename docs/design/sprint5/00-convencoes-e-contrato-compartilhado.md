# Convenções e contrato compartilhado da Sprint 5

> **Leia este documento antes de qualquer task da Sprint 5.** Ele fixa, em um só lugar, os nomes, endpoints, DTOs, códigos de erro, tabelas, pontos de encaixe e dados de demonstração que as 77 tasks (T171 a T247) usam. Como cada PBI é feito por uma pessoa diferente, em sequência, é aqui que todos confirmam que estão falando da mesma coisa. Se uma task precisar mudar algo daqui, a mudança entra neste arquivo **no mesmo Pull Request**.
>
> Os documentos seguem o Planejamento da Sprint 5 (`docs/sprint5/Planejamento_Sprint_5_ClinicalStudyPB.md`, a ser versionado na T241). Onde o planejamento pedia algo que não funciona com o código real das Sprints 1 a 4, a seção 1 explica o ajuste.

## 1. Ajustes em relação ao planejamento (e por quê)

Os ajustes marcados com **PO** mudam comportamento ou preenchem uma lacuna das regras: devem ser confirmados no Planning (T241). Enquanto não houver resposta, vale o que está aqui. Os ajustes 1 a 8 mexem na autorização de todo o sistema e precisam de resposta **antes** de I4 começar a T171.

| # | Planejamento diz | Este design faz | Motivo |
|---|---|---|---|
| 1 | `V8_33_1__study_memberships.sql` cria a tabela **e a preenche** com os dados existentes (T171) | `V8_33_1__study_memberships.sql` cria a tabela e troca o índice único de candidatos; o preenchimento é a migration Java `V8_33_2__BackfillStudyMemberships` | Não existe função de UUID comum ao PostgreSQL (`gen_random_uuid()`) e ao H2 dos testes (`RANDOM_UUID()`); o projeto nunca gerou ids em SQL de migration. A Java usa `UUID.randomUUID()` e roda nos dois bancos |
| 2 | Uma migration por PBI, "`V8_33_*` a `V8_41_*`" | PBI-40 usa `V8_40_1__report_filter_indexes.sql` (T221, índices); PBI-39 usa `V8_39_1` e `V8_39_2`; **PBI-36 não tem migration** (T193 só cria a `V8_36_1` se descobrir que precisa) | A retirada imediata grava `retiradas_participacao` com `motivo` (texto padrão quando vazio) e `registrado_por_id` (a conta do participante): as colunas e CHECKs atuais já aceitam |
| 3 | O responsável de cada estudo vira PESQUISADOR; "nenhuma conta perdeu acesso" (T171) | **Toda conta com perfil PESQUISADOR** recebe o vínculo PESQUISADOR em **todos** os estudos existentes (o responsável e as demais). O administrador remove o excesso depois. **PO** | Hoje qualquer pesquisador lê e escreve em qualquer estudo (`Permissoes.LEITURA`/`ESCRITA_PLANEJAMENTO` são globais). Só o responsável perderia acesso aos estudos dos colegas, o que contradiz "contas e vínculos existentes são preservados" |
| 4 | Papéis PESQUISADOR e PARTICIPANTE por estudo; ADMINISTRADOR e COORDENADOR globais | O vínculo PESQUISADOR exige conta de perfil **PESQUISADOR**; o vínculo PARTICIPANTE aceita conta de perfil **PARTICIPANTE ou PESQUISADOR** (a conta de dois papéis). COORDENADOR e ADMINISTRADOR não recebem vínculos. **PO** | `VinculoContaService.vincular` hoje recusa quem não tem perfil PARTICIPANTE (`CONTA_NAO_E_PARTICIPANTE`); a conta de dois papéis precisa passar |
| 5 | Resposta "404 para estudo que a pessoa não pode ver e 403 para estudo visível sem permissão de escrita" (T172) | **Duas camadas**: 1) o perfil global, como hoje (`@PreAuthorize`, 403 `ACESSO_NEGADO`); 2) o vínculo no estudo (404 sem vínculo de leitura; 403 com leitura e sem escrita) | Preserva os testes de perfil das Sprints anteriores (administrador em estudo continua 403) e acrescenta só o que o RF31 pede |
| 6 | O app "hoje recusa quem não tem o perfil PARTICIPANTE" (T175) | `Permissoes.PARTICIPANTE` passa a aceitar **perfil PARTICIPANTE ou vínculo PARTICIPANTE em algum estudo** (expressão com o bean `AutorizacaoPorEstudo`). O app aceita login com as mesmas duas condições | A conta pesquisadora no Estudo A e participante no B tem perfil PESQUISADOR; sem isso o `/api/me/**` e o login do app a recusariam |
| 7 | "na tela de usuários e na ficha do estudo, a consulta e a edição dos vínculos" (T174) | **Edição** só na tela de Usuários (administrador); a **ficha do estudo** (aba Resumo) só **consulta**, para pesquisador e coordenador. **PO** | O administrador não abre estudos na web (`navegacao.ts`: Estudos é de PESQUISADOR e COORDENADOR). Dar a ele a ficha mudaria a matriz do RF03 |
| 8 | Nada sobre quem vira PESQUISADOR de um estudo novo | `POST /api/estudos` cria o vínculo PESQUISADOR do responsável; `PUT /api/estudos/{id}` com outro responsável **acrescenta** o vínculo do novo e **mantém** o do antigo | Sem isso, um estudo novo nasceria sem ninguém que o enxergue |
| 9 | "login e `GET /api/auth/me` devolverem o perfil global e os vínculos" | `LoginResponse` ganha `perfil` e `vinculos`; `/api/auth/me` devolve `MinhaSessaoResponse` (os campos de `UsuarioResponse` mais `vinculos`). `UsuarioResponse` não muda | Os endpoints de usuários (RF01) reusam `UsuarioResponse` e não devem trazer vínculos |
| 10 | Duração "em minutos e maior que zero" (regra 2) | Duração **obrigatória** na visita prevista, entre **1 e 1440** minutos (`DURACAO_INVALIDA`). A coluna mantém `DEFAULT 60` | O teto de 24 h limita a janela de busca do conflito (ajuste 11). O `DEFAULT` mantém válidos os scripts `R__demo_*` e os inserts antigos |
| 11 | "Busque as visitas da mesma pessoa" (T180) | O término **não é gravado**: é `início + duração`, calculado no domínio e nos DTOs (`dataHoraTermino`). A busca traz as visitas não canceladas da pessoa que começam entre `novoInício − 24 h` e `novoTérmino` e a regra pura compara os intervalos | Uma coluna de término duplicaria o dado e exigiria manter os dois em sincronia |
| 12 | "bloqueando a pessoa ou a participação na transação" (T180) | A ordem de bloqueio passa a ser **conta → participação → visita agendada → solicitação**. Sem conta vinculada, começa na participação | Vale para toda a Sprint 5 (seção 4). Quem já bloqueia a participação primeiro (Sprint 4) continua válido |
| 13 | O pesquisador decide, o coordenador "consulta" (regra 5) | `POST /api/solicitacoes/{id}/atendimento` e `.../recusa` passam a `Permissoes.ESCRITA_PLANEJAMENTO` + vínculo PESQUISADOR no estudo da solicitação. O coordenador recebe 403. A efetivação de retirada legada (`.../retirada`) **continua do coordenador**. **PO** | A regra 7 mantém visíveis para o coordenador os pedidos de retirada pendentes na migração |
| 14 | "mostre no diálogo a janela válida, a data preferida e os conflitos" (T188) | Operação nova `GET /api/solicitacoes/{id}/conflitos?dataHora=` (seção 2) devolve se o horário escolhido conflita e com qual visita | O diálogo precisa avisar antes de enviar; o 409 continua sendo a garantia |
| 15 | "a chamada do participante passa a efetivar a retirada e devolver a participação já RETIRADO" (T192) | O caminho **não muda**: `POST /api/me/estudos/{estudoId}/pedido-retirada`. A resposta passa a ser `MinhaRetiradaResponse` (201). A solicitação RETIRADA nasce **já `ATENDIDA`** (ou, se havia uma pendente legada, é ela que passa a `ATENDIDA`). Motivo opcional: sem ele, o serviço grava "Retirada voluntária confirmada pelo participante no aplicativo." | Não quebra o app nem o Maestro de uma vez e mantém a trilha de pedidos que o painel e o relatório da Sprint 4 contam |
| 16 | A efetivação do coordenador exige motivo de 5 caracteres (Sprint 4, ajuste 8) | Só a retirada do **participante** aceita motivo vazio. A retirada direta do coordenador (RF16) e a efetivação legada continuam exigindo `MOTIVO_OBRIGATORIO` | O RF16 não mudou |
| 17 | "uma vaga só surge se o limite do estudo aumentar" (regra 8) | Mantido como está: a retirada não libera vaga. **PO**: se quiser liberar, mudam `ParticipacaoService.incluir` (`countByEstudoId` passa a contar só ATIVO), o painel e o RF29 | O PO decide no Planning; este design segue a regra como escrita |
| 18 | "campos obrigatórios precisam ser preenchidos" (regra 9) | O resultado numérico é gravado em `resultados_atividade.valor` como **texto canônico** (ponto decimal, sem zeros à direita desnecessários); a **unidade** do resultado vem da definição. A definição tem a mesma chave da atividade (`definicoes_avaliacao.id = acoes.id`) | Evita nova coluna e uma migration de dados; deixa a migration `V8_37_1` e a `V8_39_1` sem gerar UUID |
| 19 | "o primeiro registro não pede justificativa e toda alteração posterior pede" (regra 10) | O `PUT /api/visitas-agendadas/{id}/resultados/{acaoId}` **continua sendo o único** de escrita: cria (201) sem justificativa; se o resultado existe, exige `justificativa` (400 `JUSTIFICATIVA_OBRIGATORIA`) e grava uma `CorrecaoResultado`. Só a consulta do histórico é operação nova | Menos uma operação e nenhum cliente fica com dois caminhos |
| 20 | "toda definição existente vira a versão 1" (regra 11) e "só então torne a ligação obrigatória" (T213) | A versão 1 usa o **mesmo id da definição**; `resultados_atividade.versao_definicao_id` nasce opcional em `V8_39_1` e vira `NOT NULL` em `V8_39_2`, depois da conferência. As colunas de configuração saem de `definicoes_avaliacao` para a versão (dados copiados antes) | Duas migrations separam a conferência em banco populado da obrigatoriedade |
| 21 | Filtros de "período e situação" (RF28) | Parâmetros `de`, `ate` (datas) e `situacao` (repetível), com seis valores: `REALIZADA`, `AUSENTE`, `CANCELADA`, `PENDENTE`, `ATRASADA`, `NAO_AGENDADA`. Valem para painel, relatório e os dois CSV; o definitivo é o `docs/sprint5/indicadores.md` (T220) | Alinha as seis colunas já existentes do painel (Sprint 4, ajuste 12) com o filtro |
| 22 | "acrescente a situação EM_ESPERA ao candidato" (T227) | `EM_ESPERA` é a **sétima** situação: painel e relatório acrescentam `emEspera` à soma dos candidatos. A unicidade da entrada ativa usa a coluna `chave_ativa` (preenchida só enquanto a entrada está ativa) em uma restrição `UNIQUE` | O H2 dos testes não aceita índice único parcial (mesma razão da Sprint 4, seção 4) |
| 23 | Erros com o código da regra | `ErroResponse` ganha o campo opcional `detalhes` (objeto livre) e `ConflitoRegraException` um construtor com detalhes. O 409 `CONFLITO_DE_HORARIO` o usa para indicar a visita em conflito | A regra pede "o conflito com a visita que conflita"; hoje o formato só leva texto |
| 24 | Cada PBI "integra tudo na main" | Cada PBI entra por **Pull Request na `develop`** e a `develop` vai para a `main` também por Pull Request, ao fim de cada janela (a Sprint 4 já fez assim) | É o fluxo real do repositório; o CI roda em `develop` e `main` |
| 25 | E2E sobre "os dados de demonstração" | O teste monta a partida **pela API**; a conferência com a demonstração é manual | O job E2E do CI não carrega o perfil `demo` (Sprint 4, ajuste 16) |
| 26 | `T236` "atualizando os que mudaram de comportamento (RF20, RF19 e RF14)" | Também mudam RF16 (T194), RF12 (T182) e o RF03 (todas as telas e endpoints por papel). A lista dos testes existentes que precisam mudar está na seção 9 | A autorização por estudo atravessa todos os fluxos |

## 2. Mapa dos endpoints novos (15 operações) e das mudanças

Contrato novo em **`docs/api/openapi-sprint5.yaml`** (criado na T174). Cada PBI acrescenta só os caminhos da sua fatia. Perfis: **A** administrador, **C** coordenador, **P** pesquisador, **Part** participante. "Leitura" = P e C, **mais** o vínculo no estudo para o P (seção 3). O administrador nunca acessa estudos.

| # | Operação | Perfis | Sucesso | PBI · task |
|---|---|---|---|---|
| 1 | `GET /api/usuarios/{usuarioId}/vinculos` | A | 200 `List<VinculoResponse>` | 33 · T174 |
| 2 | `POST /api/usuarios/{usuarioId}/vinculos` | A | 201 `VinculoResponse` | 33 · T174 |
| 3 | `DELETE /api/vinculos/{vinculoId}` | A | 204 | 33 · T174 |
| 4 | `GET /api/estudos/{estudoId}/vinculos` | Leitura | 200 `List<VinculoResponse>` | 33 · T174 |
| 5 | `GET /api/visitas-agendadas/{visitaAgendadaId}/historico-horarios` | Leitura | 200 `List<HistoricoHorarioResponse>` | 35 · T185 |
| 6 | `GET /api/solicitacoes/{solicitacaoId}/conflitos?dataHora=` | Leitura | 200 `VerificacaoHorarioResponse` | 35 · T185 |
| 7 | `GET /api/visitas/{visitaId}/acoes/{acaoId}/definicao` | Leitura | 200 `DefinicaoAvaliacaoResponse` | 37 · T200 |
| 8 | `PUT /api/visitas/{visitaId}/acoes/{acaoId}/definicao` | P | 200 `DefinicaoAvaliacaoResponse` | 37 · T200 |
| 9 | `GET /api/visitas-agendadas/{visitaAgendadaId}/resultados/{acaoId}/correcoes` | Leitura | 200 `List<CorrecaoResponse>` | 38 · T208 |
| 10 | `GET /api/visitas/{visitaId}/acoes/{acaoId}/definicao/versoes` | Leitura | 200 `List<VersaoDefinicaoResponse>` | 39 · T215 |
| 11 | `POST /api/visitas/{visitaId}/acoes/{acaoId}/definicao/versoes` | P | 201 `VersaoDefinicaoResponse` | 39 · T215 |
| 12 | `GET /api/estudos/{estudoId}/lista-espera` | Leitura | 200 `List<EntradaListaEsperaResponse>` | 41 · T229 |
| 13 | `POST /api/estudos/{estudoId}/lista-espera` | C | 201 `EntradaListaEsperaResponse` | 41 · T229 |
| 14 | `DELETE /api/estudos/{estudoId}/lista-espera/{entradaId}` | C | 204 | 41 · T229 |
| 15 | `POST /api/estudos/{estudoId}/lista-espera/incluir-proximo` | C | 201 `InclusaoDaListaResponse` | 41 · T229 |

**Operações existentes que mudam** (descritas no YAML da sprint onde já estão, com a task que muda):

| Operação | Mudança | Task |
|---|---|---|
| `POST /api/auth/login` e `GET /api/auth/me` | `perfil` e `vinculos` | T175 |
| Todas as de `/api/estudos/**`, `/api/participacoes/**`, `/api/candidatos/**`, `/api/visitas/**`, `/api/visitas-agendadas/**`, `/api/solicitacoes/**`, `/api/paineis/**` | Autorização por estudo: 404 sem vínculo, 403 sem escrita | T173 |
| `/api/me/**` | `Permissoes.PARTICIPANTE` com o vínculo (ajuste 6) | T172, T175 |
| `POST /api/participacoes/{id}/visitas-agendadas`, `PUT /api/visitas-agendadas/{id}`, `POST /api/estudos/{id}/visitas`, `PUT .../visitas/{id}` | `duracaoMinutos` na entrada; `409 CONFLITO_DE_HORARIO` no agendamento e no reagendamento | T179, T181 |
| `POST /api/solicitacoes/{id}/atendimento` e `.../recusa` | Perfil P (ajuste 13); histórico de horários gravado | T185, T187 |
| `POST /api/me/estudos/{estudoId}/pedido-retirada` | Efetiva a retirada; resposta `MinhaRetiradaResponse` | T192, T193 |
| `PUT /api/visitas-agendadas/{id}/resultados/{acaoId}` | Valida pela definição; `justificativa` na alteração | T201, T207 |
| `GET /api/visitas-agendadas/{id}/resultados` e `GET .../agenda` | `completa`, `obrigatoriasPendentes` | T203 |
| `GET .../painel`, `GET .../relatorio`, `.../recrutamento.csv`, `.../acompanhamento.csv` | `de`, `ate`, `situacao` | T222 |
| `POST /api/estudos/{id}/participantes` | Bloqueia fora da ordem da fila | T228 |

### Testes de contrato (atenção)

- `ContratoOpenApiSprint4Test` compara os caminhos da API com o regex da Sprint 4. Os caminhos novos o fazem falhar: a **T174** cria o `ContratoOpenApiSprint5Test` (mesmo método do da Sprint 4) com o regex dos caminhos da Sprint 5 e **ajusta o regex do da Sprint 4** para não contá-los.
- Regex da Sprint 5: `^/api/(usuarios/\{usuarioId}/vinculos|vinculos/\{vinculoId}|estudos/\{estudoId}/(vinculos|lista-espera(/.*)?)|visitas-agendadas/\{visitaAgendadaId}/(historico-horarios|resultados/\{acaoId}/correcoes)|solicitacoes/\{solicitacaoId}/conflitos|visitas/\{visitaId}/acoes/\{acaoId}/definicao(/versoes)?)$`.
- Cada PBI atualiza a contagem de operações: 4 (PBI-33), 6 (PBI-35), 8 (PBI-37), 9 (PBI-38), 11 (PBI-39) e 15 (PBI-41).
- Campos novos em DTOs que já existem (seção 3.2) são descritos no YAML onde o schema está (`openapi-sprint3.yaml` ou `openapi-sprint4.yaml`): o teste compara os campos do YAML com os do record.
- Os scripts `api:tipos` da web e do app passam a gerar também `src/api/schema-sprint5.d.ts`.

## 3. Autorização por estudo

### 3.1 Papéis e camadas

| Papel no estudo | Origem | Pode |
|---|---|---|
| `ADMINISTRADOR` | Perfil global | Nada em estudos (como hoje). Gerencia usuários e vínculos |
| `COORDENADOR` | Perfil global | Ler todos os estudos; escrever recrutamento (candidatos, avaliação, consentimento, inclusão, agendamento, desfecho, retirada, lista de espera) em todos |
| `PESQUISADOR` | Vínculo `PESQUISADOR` | Ler e escrever planejamento, resultados e decisões **só nos estudos vinculados** |
| `PARTICIPANTE` | Vínculo `PARTICIPANTE` | `/api/me/**`, **só as próprias participações** |

Camada 1, o perfil global (`@PreAuthorize`, **403**), roda antes. Camada 2, o vínculo, roda dentro do método com `AutorizacaoPorEstudo`:

| Situação da conta | Estudo que ela pode ler | Leitura | Escrita |
|---|---|---|---|
| COORDENADOR | todos | 200 | conforme a matriz (403 se a operação for do pesquisador) |
| PESQUISADOR com vínculo no estudo | o do vínculo | 200 | conforme a matriz (403 se a operação for do coordenador) |
| PESQUISADOR sem vínculo no estudo | nenhum | **404** | **404** |
| PARTICIPANTE (vínculo) | nenhum em `/api/estudos/**` | 403 (camada 1) | 403 |

### 3.2 O componente

`security/AutorizacaoPorEstudo` (`@Component`, `@Transactional(readOnly = true)`), com as operações:

- `PapelNoEstudo papelDe(UUID estudoId)`: `ADMINISTRADOR`, `COORDENADOR`, `PESQUISADOR`, `PARTICIPANTE` ou `NENHUM`, pela conta do `SecurityContext` e uma consulta ao vínculo **a cada requisição** (sem cache e sem claim nova no token: o vínculo removido vale na hora).
- `void exigir(UUID estudoId, Operacao operacao)`: lança `RecursoNaoEncontradoException` (404) ou `AcessoNegadoException` (403, `ACESSO_NEGADO`).
- `UUID estudoDe...(UUID filhoId)`: um método por tipo de filho (participação, candidato, visita agendada, solicitação, ação, critério), cada um com uma consulta de projeção, para os endpoints que só recebem o id do filho.
- `boolean temVinculoDeParticipante()`: usado pelo `Permissoes.PARTICIPANTE`.
- `Set<UUID> estudosLegiveis()`: ids para filtrar listagens (`null` quando a conta é coordenadora, que lê todos).

`Operacao`: `LER`, `ESCREVER_PLANEJAMENTO` (critérios, visitas, atividades, definições, transições, edição do estudo), `ESCREVER_RECRUTAMENTO` (candidatos, avaliação, consentimento, inclusão, agendamento, desfecho, retirada, lista de espera), `ESCREVER_RESULTADOS`, `DECIDIR_REAGENDAMENTO`. A matriz papel × operação fica em `docs/sprint5/matriz-de-permissoes.md` (T172) e é o contrato da T173 e da T238.

## 4. Formato dos DTOs

Records em `controller.dto`, com `@Schema`. Entrada de data e hora local sem fuso (`yyyy-MM-ddTHH:mm`); saída `OffsetDateTime` no fuso do `Clock` da aplicação; datas puras `yyyy-MM-dd`.

### 4.1 DTOs novos

```jsonc
// VinculoRequest                         // VinculoResponse
{ "estudoId": "uuid",                     { "id": "uuid", "usuarioId": "uuid", "usuarioNome": "…", "usuarioEmail": "…",
  "papel": "PESQUISADOR" }                  "estudoId": "uuid", "estudoTitulo": "…", "papel": "PESQUISADOR",
// só PESQUISADOR é aceito no POST           "criadoPorNome": "…", "criadoEm": "…" }

// VinculoDaSessao (dentro de LoginResponse e MinhaSessaoResponse)
{ "estudoId": "uuid", "estudoTitulo": "…", "papel": "PARTICIPANTE" }

// LoginResponse                          // MinhaSessaoResponse (GET /api/auth/me)
{ "token": "…", "tipo": "Bearer",         { "id": "uuid", "nome": "…", "email": "…", "perfil": "PESQUISADOR", "ativo": true,
  "perfil": "PESQUISADOR",                  "vinculos": [ { "estudoId": "…", "estudoTitulo": "…", "papel": "PESQUISADOR" } ] }
  "vinculos": [ … ] }

// VerificacaoHorarioResponse                      // ErroResponse (campo novo)
{ "conflita": true,                                { "status": 409, "codigoRegra": "CONFLITO_DE_HORARIO", "mensagem": "…",
  "visitaEmConflito": { "visitaAgendadaId": "uuid",  "detalhes": { "visitaAgendadaId": "uuid", "visitaNome": "Retorno A",
    "visitaNome": "Retorno A", "estudoTitulo": "…",    "estudoTitulo": "…", "dataHora": "…", "dataHoraTermino": "…" } }
    "dataHora": "…", "dataHoraTermino": "…" } }

// HistoricoHorarioResponse
{ "id": "uuid", "visitaAgendadaId": "uuid", "horarioAnterior": "…", "horarioNovo": "…",
  "origem": "PEDIDO",                       // COORDENADOR | PEDIDO
  "solicitacaoId": "uuid", "autorNome": "…", "criadoEm": "…" }

// MinhaRetiradaResponse (201)
{ "solicitacao": { /* MinhaSolicitacaoResponse, situacao ATENDIDA */ }, "situacaoParticipacao": "RETIRADO",
  "dataRetirada": "2027-01-11", "visitasCanceladas": 2, "pedidosReagendamentoEncerrados": 1 }

// DefinicaoAvaliacaoRequest / Response              // VersaoDefinicaoResponse
{ "tipo": "NUMERICA", "unidade": "mmHg",              { "id": "uuid", "numero": 2, "tipo": "NUMERICA", "unidade": "mmHg",
  "obrigatoria": true, "minimo": 60.00,                 "obrigatoria": true, "minimo": 40.00, "maximo": 220.00,
  "maximo": 200.00 }                                    "vigente": true, "emUso": true, "autorNome": "…", "criadoEm": "…" }
// Response = Request + { "acaoId", "versaoVigente": 1, "versaoNumero": 1, "emUso": false }

// CorrecaoResponse
{ "id": "uuid", "resultadoId": "uuid", "valorAnterior": "118", "valorNovo": "120", "justificativa": "Erro de digitação",
  "autorNome": "…", "criadoEm": "…", "versaoDefinicao": 1 }

// EntradaListaEsperaResponse                              // InclusaoDaListaResponse
{ "id": "uuid", "posicao": 1, "candidatoId": "uuid",       { "participacao": { /* ParticipacaoResponse */ },
  "candidatoCodigo": "CAND-007", "candidatoNome": "…",       "removidosDaVez": [ { "candidatoId": "uuid",
  "entrouEm": "…", "responsavelNome": "…",                     "candidatoCodigo": "CAND-006", "motivo": "PERDEU_ELEGIBILIDADE" } ] }
  "situacao": "ATIVA" }                                  // situacao: ATIVA | INCLUIDA | REMOVIDA
```

### 4.2 Campos novos em DTOs existentes (compatíveis, só acrescentam)

| DTO | Campos novos | Task |
|---|---|---|
| `VisitaRequest` | `duracaoMinutos` (obrigatório, 1 a 1440) | T179 |
| `VisitaResponse` (visita prevista) | `duracaoMinutos` | T179 |
| `VisitaAgendadaResponse`, `AgendaItemResponse`, `VisitaDoParticipanteResponse`, `MinhaVisitaResponse`, `HistoricoParticipanteResponse.VisitaDoHistorico` | `duracaoMinutos`, `dataHoraTermino` | T181 |
| `ResultadoRequest` | `justificativa` (opcional; obrigatória na alteração, 5 a 500) | T207 |
| `ResultadoAtividadeResponse` | `corrigido` (boolean), `versaoDefinicao`, `tipo`, `minimo`, `maximo` (da versão do resultado) | T203, T207, T215 |
| `ResultadosDaVisitaResponse` | `completa`, `obrigatoriasPendentes` (lista `{acaoId, nome}`) | T203 |
| `AtividadeComResultadoResponse` | `definicao` (`{tipo, unidade, obrigatoria, minimo, maximo, versaoNumero}`) | T203 |
| `AgendaItemResponse`, `VisitaAgendadaResponse` | `avaliacaoIncompleta` (boolean) e `obrigatoriasPendentes` (nomes) | T203 |
| `SolicitacaoResponse` | `historicoHorarios` (quantidade de linhas do histórico da visita) e `decididoPor` (nome) | T188 |
| `MinhaSolicitacaoResponse` | `horarioVigente` (data e hora atual da visita) | T189 |
| `PainelEstudoResponse`, `RelatorioEstudoResponse` | `filtro` (`{de, ate, situacoes}`), `reagendadas`, `retiradasNoPeriodo`, `candidatos.emEspera` | T221, T231 |
| `ParticipacaoResponse` | `origem` (`DIRETA` ou `LISTA_DE_ESPERA`) | T228 |
| `ErroResponse` | `detalhes` (objeto livre, opcional) | T181 |

`podeSolicitarRetirada` e `podeConfirmar` continuam calculados **no servidor**, como na Sprint 4.

## 5. Regras, ordem de verificação e códigos de erro

Formato único: **409** `ConflitoRegraException`, **400** `ValidacaoRegraException` ou `VALIDACAO_CAMPOS`, **404** `RECURSO_NAO_ENCONTRADO`, **403** `ACESSO_NEGADO`.

| Código | HTTP | Quando | Criado em |
|---|---|---|---|
| `VINCULO_DUPLICADO` | 409 | A conta já tem vínculo (qualquer papel) com o estudo | T174 |
| `PAPEL_CONFLITANTE_NO_ESTUDO` | 409 | Vínculo com papel diferente do que a conta já tem naquele estudo | T174 |
| `CONTA_INATIVA` (existe) | 409 | Vincular conta desativada | T174 |
| `PERFIL_INCOMPATIVEL_COM_O_PAPEL` | 409 | Vínculo PESQUISADOR para conta que não é PESQUISADOR | T174 |
| `PAPEL_NAO_GERENCIAVEL` | 409 | POST de vínculo PARTICIPANTE (é do coordenador), ou DELETE de vínculo PARTICIPANTE | T174 |
| `ULTIMO_PESQUISADOR_DO_ESTUDO` | 409 | Remover o único vínculo PESQUISADOR do estudo | T174 |
| `DURACAO_INVALIDA` | 400 | Duração ausente, menor que 1 ou maior que 1440 | T179 |
| `CONFLITO_DE_HORARIO` | 409 | O intervalo `[início, término)` encosta em visita não cancelada da mesma pessoa | T180 |
| `ESTUDO_FORA_DE_RECRUTAMENTO_OU_EXECUCAO` (existe) | 409 | Aprovar fora desses estados | T187 |
| `DATA_FORA_DA_JANELA` (existe) | 409 | Aprovar fora da janela da visita prevista | T187 |
| `DEFINICAO_NUMERICA_SO_PARA_AVALIACAO` | 409 | Definir tipo NUMERICA em atividade que não é `AVALIACAO_CLINICA` | T201 |
| `MINIMO_MAIOR_QUE_MAXIMO` | 400 | Mínimo maior que o máximo | T201 |
| `UNIDADE_OBRIGATORIA` | 400 | Definição NUMERICA sem unidade | T201 |
| `DEFINICAO_JA_UTILIZADA` | 409 | Alterar definição que já tem resultado (use nova versão a partir da T216) | T201 |
| `VALOR_NAO_NUMERICO` | 400 | Valor que não é número decimal (ponto) | T201 |
| `CASAS_DECIMAIS_EXCEDIDAS` | 400 | Mais de 2 casas decimais | T201 |
| `VALOR_FORA_DOS_LIMITES` | 400 | Abaixo do mínimo ou acima do máximo da versão | T201 |
| `CAMPO_OBRIGATORIO` | 400 | Avaliação obrigatória enviada vazia, ou apagar valor obrigatório já gravado | T201 |
| `VALOR_OBRIGATORIO` (existe) | 400 | Valor vazio em avaliação **não** obrigatória | Sprint 3 |
| `JUSTIFICATIVA_OBRIGATORIA` | 400 | Alteração de resultado sem justificativa de 5 a 500 caracteres | T207 |
| `VERSAO_SEM_ALTERACAO` | 409 | Criar nova versão idêntica à vigente | T214 |
| `PARAMETRO_INVALIDO` (existe) | 400 | Período invertido, `situacao` desconhecida, paginação inválida | T222 |
| `LISTA_ESPERA_SEM_LIMITE_ATINGIDO` | 409 | Entrar na lista com vaga livre | T228 |
| `ESTUDO_FORA_DE_RECRUTAMENTO` (existe) | 409 | Entrar ou incluir pela lista fora do recrutamento | T228 |
| `CANDIDATO_NAO_ELEGIVEL` e `CONSENTIMENTO_AUSENTE` (existem) | 409 | Entrar na lista ou incluir sem elegibilidade ou consentimento | T228 |
| `CANDIDATO_JA_NA_LISTA` | 409 | Segunda entrada ativa do mesmo candidato | T228 |
| `FORA_DA_ORDEM_DA_FILA` | 409 | Incluir candidato que não é o primeiro quando há fila ativa | T228 |
| `FILA_VAZIA` | 409 | Incluir o próximo sem entrada ativa | T228 |
| `SEM_VAGA_PARA_INCLUIR` | 409 | Incluir o próximo com o limite ainda atingido (`VAGAS_ESGOTADAS` continua existindo na inclusão direta) | T228 |

Os erros que o planejamento cita em palavras já têm código e **não ganham outro**: pedido já respondido é `SOLICITACAO_JA_RESPONDIDA`, participante inativo é `PARTICIPANTE_RETIRADO`, justificativa ausente na recusa é `RESPOSTA_OBRIGATORIA` e retirada de quem já saiu é `PARTICIPANTE_JA_RETIRADO` (todos da Sprint 4).

Ordem de verificação (para no primeiro erro):

- **Autorização de qualquer operação de estudo:** perfil global (403) → vínculo (404/403) → regras abaixo.
- **Agendar e reagendar (RF12, RF23):** 404 → regras do RF12 (estado do estudo, participação ativa, janela, passado, visita agendada) → `CONFLITO_DE_HORARIO` (por último, para a janela e o passado terem prioridade).
- **Aprovar reagendamento (RF24):** 404 → `TIPO_DE_SOLICITACAO_INCOMPATIVEL` → `SOLICITACAO_JA_RESPONDIDA` → `PARTICIPANTE_RETIRADO` → estado do estudo → `DATA_FORA_DA_JANELA` → `DATA_NO_PASSADO` → `CONFLITO_DE_HORARIO`.
- **Recusar:** 404 → `RETIRADA_NAO_PODE_SER_RECUSADA` → `SOLICITACAO_JA_RESPONDIDA` → `RESPOSTA_OBRIGATORIA`.
- **Retirada pelo participante:** 404 → `ESTUDO_ENCERRADO` → `PARTICIPANTE_JA_RETIRADO` → `CIENCIA_OBRIGATORIA`. (O `PEDIDO_RETIRADA_PENDENTE` da Sprint 4 deixa de existir para pedidos novos: ver T193.)
- **Definição e resultado:** 404 → `ESTUDO_ENCERRADO` → `PARTICIPANTE_RETIRADO` → `VISITA_NAO_REALIZADA` → regras da categoria → `CAMPO_OBRIGATORIO` → número → casas → limites → `JUSTIFICATIVA_OBRIGATORIA` (só na alteração).
- **Lista de espera:** 404 → estado do estudo → `CANDIDATO_JA_NA_LISTA` → `LISTA_ESPERA_SEM_LIMITE_ATINGIDO` → `CANDIDATO_NAO_ELEGIVEL` → `CONSENTIMENTO_AUSENTE`.

### Concorrência

1. A ordem de bloqueio é **conta → participação → visita agendada → solicitação** (`SELECT ... FOR UPDATE`, `@Lock(PESSIMISTIC_WRITE)`). Pular um nível é permitido; inverter, não. O bloqueio da **conta** só existe quando a participação tem conta vinculada, e só os fluxos que **gravam horário** (agendar, reagendar, aprovar) o tomam, porque só eles podem criar sobreposição entre estudos.
2. **Bloquear antes de carregar.** Obtenha os ids por projeção, bloqueie e só então leia o estado (a lição da Sprint 4: a entidade carregada antes do bloqueio fica antiga no contexto do Hibernate).
3. O **estudo** continua sendo bloqueado sozinho (`EstudoRepository.buscarComBloqueio`) por inclusão, entrada na lista e alteração de limite; ele vem **antes** de qualquer participação.
4. Resultado e correção: bloqueie a **visita agendada** e depois a linha do resultado, para duas correções simultâneas darem um sucesso e um 409 (a `@Version` do `ResultadoAtividade` devolve o conflito).
5. Nova versão de definição: bloqueie a **definição** (`id` da atividade) antes de calcular o próximo número.
6. A restrição `UNIQUE` é a última defesa e o serviço devolve o 409 com o código da regra; não use índice único parcial (H2).

## 6. Banco de dados

| Migration | Conteúdo |
|---|---|
| `V8_33_1__study_memberships.sql` (T171) | Tabela `vinculos_estudo`: `id UUID`, `usuario_id`, `estudo_id`, `papel VARCHAR(20)`, `criado_por_id`, `criado_em TIMESTAMP`; `UNIQUE (usuario_id, estudo_id)`; `CHECK papel IN ('PESQUISADOR','PARTICIPANTE')`; FKs `ON DELETE RESTRICT`; índice por `estudo_id`. Troca `uk_candidatos_usuario` (`usuario_id`) por `uk_candidatos_usuario_estudo` (`usuario_id, estudo_id`) |
| `V8_33_2__BackfillStudyMemberships.java` (T171) | PESQUISADOR para toda conta ativa de perfil PESQUISADOR em todos os estudos; PARTICIPANTE para cada candidato com conta e participação. Repetível e idempotente (`INSERT` só do que falta) |
| `V8_34_1__visit_duration.sql` (T178) | `duracao_minutos INTEGER NOT NULL DEFAULT 60` em `visitas_planejadas` e em `visitas_agendadas`; `CHECK (duracao_minutos BETWEEN 1 AND 1440)` |
| `V8_35_1__visit_schedule_history.sql` (T186) | `historico_horarios_visita`: `id`, `visita_agendada_id`, `horario_anterior`, `horario_novo`, `origem`, `solicitacao_id` (opcional), `autor_id`, `criado_em`; índice por visita |
| `V8_37_1__evaluation_definition.sql` (T199) | `definicoes_avaliacao` com `id` = id da atividade: `tipo`, `unidade`, `obrigatoria`, `minimo NUMERIC(14,2)`, `maximo NUMERIC(14,2)`, auditoria; `CHECK` de tipo e de `minimo <= maximo`; preenche `TEXTO` para cada atividade `AVALIACAO_CLINICA` |
| `V8_38_1__result_corrections.sql` (T206) | `correcoes_resultado`: `id`, `resultado_id`, `valor_anterior`, `valor_novo`, `justificativa`, `autor_id`, `criado_em`, `versao_definicao_id` (opcional); só `INSERT` |
| `V8_39_1__definition_versions.sql` (T213) | `versoes_definicao_avaliacao`; versão 1 de cada definição (`id` igual ao da definição); `resultados_atividade.versao_definicao_id` (opcional) preenchido; as colunas de configuração saem de `definicoes_avaliacao` depois de copiadas; `versao_vigente` |
| `V8_39_2__result_version_required.sql` (T213) | `versao_definicao_id` passa a `NOT NULL`, depois da conferência |
| `V8_40_1__report_filter_indexes.sql` (T221) | Índices por `(estudo)`/data agendada e situação das visitas, data de retirada e histórico de horários |
| `V8_41_1__waiting_list.sql` (T227) | `entradas_lista_espera`; recria `chk_candidatos_situacao` com `EM_ESPERA` |

Regras: nenhuma migration apaga **dado**; sem `ON DELETE CASCADE` nas novas FKs; cada uma é testada em banco vazio e em banco populado até a versão anterior (modelo: `MigracaoSeguraTest`) e no job `Backend (testes no PostgreSQL)`. A T235 repete isso sobre um banco da `release2`.

## 7. Nomes no código

**Backend** (`UEPB.ESWII.ClinicalStudyPB`)

| Camada | Classes novas |
|---|---|
| `domain.enums` | `PapelNoEstudo` (`ADMINISTRADOR`, `COORDENADOR`, `PESQUISADOR`, `PARTICIPANTE`, `NENHUM`), `PapelVinculo` (`PESQUISADOR`, `PARTICIPANTE`), `OrigemDoReagendamento` (`COORDENADOR`, `PEDIDO`), `TipoDefinicao` (`TEXTO`, `NUMERICA`), `SituacaoEntradaListaEspera` (`ATIVA`, `INCLUIDA`, `REMOVIDA`); `SituacaoCandidato` ganha `EM_ESPERA` |
| `domain.model` | `VinculoEstudo`, `HistoricoHorarioVisita`, `DefinicaoAvaliacao`, `VersaoDefinicaoAvaliacao`, `CorrecaoResultado`, `EntradaListaEspera`; `VisitaPlanejada` e `VisitaAgendada` ganham `duracaoMinutos`; `ResultadoAtividade` ganha `versaoDefinicao` |
| `domain.regra` | `RegraConflitoDeHorario`, `RegraDefinicaoAvaliacao`, `RegraValorNumerico`, `RegraListaEspera` (todas puras, sem Spring) |
| `repository` | `VinculoEstudoRepository`, `HistoricoHorarioVisitaRepository`, `DefinicaoAvaliacaoRepository`, `VersaoDefinicaoAvaliacaoRepository`, `CorrecaoResultadoRepository`, `EntradaListaEsperaRepository` |
| `security` | `AutorizacaoPorEstudo`, `Operacao`, `AcessoNegadoException` |
| `service` | `VinculoEstudoService`, `ConflitoDeHorarioService`, `HistoricoHorarioService`, `DefinicaoAvaliacaoService`, `CorrecaoResultadoService`, `FiltroDeAcompanhamento` (objeto de filtro único), `ListaEsperaService` |
| `controller` | `VinculoController`, `DefinicaoAvaliacaoController`, `ListaEsperaController`; `AuthController`, `AgendaController`, `PainelController`, `RelatorioController`, `SolicitacaoController`, `ResultadoAtividadeController` ganham operações ou parâmetros |
| `db.migration` | `V8_33_2__BackfillStudyMemberships` |

Permissões: `Permissoes` ganha `DECISAO_REAGENDAMENTO = "hasRole('PESQUISADOR')"` e `ADMINISTRACAO = "hasRole('ADMINISTRADOR')"`; `PARTICIPANTE` passa a combinar perfil e vínculo (ajuste 6).

**Web** (`web/ClinicalStudyPB/src`): `api/vinculos.ts`, `api/definicoes.ts`, `api/listaEspera.ts`; `contexts/` (`papeis.ts`, `usePapelNoEstudo`), `pages/usuarios/VinculosDoUsuario.tsx`, `pages/estudos/detalhe/abas/` (`PainelVinculos` no Resumo), `pages/estudos/detalhe/solicitacoes/` (diálogos Atender e Recusar do pesquisador), `pages/estudos/detalhe/acompanhamento/` (`HistoricoHorarios`, `HistoricoCorrecoes`, `DialogoCorrigir`), `pages/estudos/detalhe/abas/` (`FormularioDefinicao`, `ListaDeVersoes`), `pages/estudos/detalhe/filtros/` (`FiltroAcompanhamento`), `pages/estudos/detalhe/listaespera/` (`AbaListaEspera`).

**Mobile** (`mobile/ClinicalStudyPB/src`): `contexts/sessao.tsx` (aceita vínculo), `api/solicitacoes.ts` (decisão e horário vigente, retirada imediata), `app/estudos/retirada.tsx`, `app/pedidos.tsx`, `components/CartaoSolicitacao.tsx`.

**E2E:** specs `papeis-por-estudo.spec.ts` (T177), `duracao-conflito.spec.ts` (T184), `decisao-reagendamento.spec.ts` (T191), `retirada-imediata.spec.ts` (T198), `avaliacao-numerica.spec.ts` (T205), `correcao-resultado.spec.ts` (T212), `versoes-definicao.spec.ts` (T219), `filtros-acompanhamento.spec.ts` (T226), `lista-espera.spec.ts` (T233); capturas `rf31-*` a `rf23-*` copiadas para `docs/imagens/sprint5/`; fluxos Maestro `.maestro/fluxo-papeis.yaml`, `.maestro/fluxo-decisao.yaml`, `.maestro/fluxo-retirada-imediata.yaml` e `.maestro/e2e-release3.yaml` (T237).

**Documentos** (`docs/sprint5/`): `matriz-de-permissoes.md` (T172), `indicadores.md` (T220), `ata-planning-sprint5.md` (T241), `bastao-pbi-NN.md` (cada PBI), `checkpoint-08-01.md` e `checkpoint-29-01.md` (T242), `clone-limpo-release3.md` (T238), `migracao-release2.md` (T235), `problemas-conhecidos-release3.md` (T239), `roteiro-apresentacao-release3.md` (T247), `Planejamento_Sprint_5_ClinicalStudyPB.md` (T241).

## 8. Dados de demonstração (perfil `demo`)

Ids no padrão `d8500000-0000-4000-8000-00000000PPNN` (`PP` = PBI, `NN` sequência). Datas relativas a `CURRENT_DATE` (**D**), `INSERT ... WHERE NOT EXISTS`, senha de todos os usuários `senha-de-teste` (mesmo hash BCrypt do `R__dados_demonstracao.sql`). Cada PBI acrescenta **um** script repetível em `db/demo/`; os da Sprint 4 só mudam onde a regra mudou.

| Script | Estudo (id `…`) | O que cria |
|---|---|---|
| `R__demo_33_papeis_por_estudo.sql` (T177) | **"Demo - Papéis por estudo A"** (`3301`, `EXECUCAO`) e **"... B"** (`3302`, `EXECUCAO`) | Conta nova `demo.doispapeis@clinicalstudy.test` (perfil PESQUISADOR): vínculo PESQUISADOR no A e, no B, participante `CAND-001` "Pessoa Ípsilon (Ficticia)" com vínculo PARTICIPANTE e duas visitas futuras. O responsável do B é `demo.pesquisador@clinicalstudy.test` (que, por sua vez, não vê o A) |
| `R__demo_34_duracao_conflito.sql` (T184) | "Demo - Duração e conflito" (`3401`) | Visitas previstas de 30 e 60 minutos; `CAND-001` com visita D+3 10:00-11:00 e uma livre às 11:00 (fronteira); `CAND-002` com visita cancelada que não bloqueia; a conta de dois papéis com visita no estudo B às 10:30 (conflito entre estudos) |
| `R__demo_35_decisao_reagendamento.sql` (T191) | o estudo da Sprint 4 (`2601`) | Dois pedidos pendentes de reagendamento decididos pelo pesquisador; histórico de horários de uma visita já aprovada |
| `R__demo_36_retirada_imediata.sql` (T198) | "Demo - Retirada imediata" (`3601`) | Um participante com duas visitas futuras e um pedido de reagendamento pendente (para ver o cancelamento e o encerramento) e uma retirada legada pendente |
| `R__demo_37_avaliacao_numerica.sql` (T205) | "Demo - Avaliações numéricas" (`3701`) | Atividade "Pressão sistólica" (mmHg, 60 a 200, obrigatória) e "Observação clínica" (texto); uma visita realizada com resultado, outra incompleta |
| `R__demo_38_correcoes.sql` (T212) | o estudo `3701` | Um resultado corrigido duas vezes, com justificativas |
| `R__demo_39_versoes.sql` (T219) | o estudo `3701` | A versão 2 da "Pressão sistólica" (40 a 220) com um resultado novo e um antigo |
| `R__demo_40_filtros.sql` (T226) | "Demo - Filtros do acompanhamento" (`4001`) | Cancelamento, reagendamento e retirada em datas diferentes, para os totais do painel e do relatório com e sem filtro |
| `R__demo_41_lista_espera.sql` (T233) | "Demo - Lista de espera" (`4101`) | Estudo lotado (3 de 3) e quatro candidatos elegíveis e consentidos, três na lista, um que perdeu a elegibilidade |
| `R__demo_42_release3_consolidada.sql` (T234) | todos | Só conferências e ajustes de ordem; nenhum dado novo |

**Contas fictícias novas:** `demo.doispapeis@clinicalstudy.test` (PESQUISADOR com dois papéis). As demais reaproveitam `demo.pesquisador@`, `demo.coordenador@`, `demo.admin@`, `demo.solicitante@` e `participante@clinicalstudy.test`. A T234 atualiza a tabela de contas do README.

**Testes existentes que precisam mudar:** `DemoDataIntegrationTest` conta `visitas_agendadas` e `participacoes` no banco inteiro; os estudos novos mudam os números. A T177 passa a filtrar essas consultas pelos estudos das Sprints 3 e 4, sem mudar os números esperados (o mesmo cuidado da Sprint 4, T128).

Os dados envelhecem: depois de alguns dias, as visitas "futuras" ficam no passado. Antes de um E2E ou de uma apresentação, recrie o banco (`docker compose down -v`).

## 9. Testes existentes que mudam de comportamento

| Teste | Muda porque | Task |
|---|---|---|
| `PermissaoAcessoIntegrationTest`, `MeEndpointTest`, `MeIsolamentoEndpointTest` | Autorização por estudo; `/api/me/**` com vínculo | T173, T176 |
| `ContaParticipanteEndpointTest`, `ContaParticipanteConcorrenciaTest`, `RegrasDeContaIntegrationTest` | Perfil PESQUISADOR passa a ser aceito; unicidade por `(conta, estudo)` | T171, T174 |
| `AgendamentoEndpointTest`, `AgendamentoRegrasEndpointTest`, `AgendamentoConcorrenciaTest`, `VisitaRequestValidacaoTest`, `VisitaEndpointTest` | Duração obrigatória; conflito | T179, T183 |
| `SolicitacaoEndpointTest`, `SolicitacaoIsolamentoEndpointTest`, `AtendimentoSolicitacaoServiceTest`, `AtendimentoTransacaoTest`, `SolicitacaoConcorrenciaTest` | O pesquisador decide; histórico; conflito | T187, T190 |
| `PedidoRetiradaEndpointTest`, `PedidoRetiradaConcorrenciaTest`, `SolicitacaoParticipanteServiceTest`, `EfetivacaoRetiradaTest`, `RetiradaServiceTest`, `DemoSolicitacoesTest` | A retirada é imediata | T193, T197 |
| `ResultadoAtividadeServiceTest`, `ResultadoAtividadeEndpointTest`, `ResultadoRequestValidacaoTest`, `ResultadoAtividadeDemoTest` | Definição, obrigatoriedade, justificativa, versão | T201, T204, T211, T218 |
| `PainelServiceTest`, `PainelEndpointTest`, `RelatorioServiceTest`, `RelatorioEndpointTest`, `RelatorioPainelConsistenciaTest`, `ExportadorCsvTest` | Filtro único; novas colunas | T225 |
| `ParticipacaoServiceTest`, `ParticipacaoEndpointTest`, `ParticipacaoConcorrenciaTest`, `CandidatoServiceTest` | `EM_ESPERA` e ordem da fila | T232 |
| `ContratoOpenApiSprint4Test`, `SwaggerSprint4Test`, `FlywayMigrationIntegrationTest`, `DemoDataIntegrationTest` | Contagens e regex; novas migrations | T174, T177 |
| Web: `acesso-por-perfil.spec.ts`, `solicitacoes-reagendamento.spec.ts`, `retirada-voluntaria.spec.ts`; app: `fluxo-solicitacoes.yaml`, `e2e-release2.yaml` | Papel por estudo; decisão e retirada | T177, T191, T198, T236, T237 |

## 10. Pontos de encaixe

| Encaixe | Entregue por | Quem usa |
|---|---|---|
| `AutorizacaoPorEstudo` e `docs/sprint5/matriz-de-permissoes.md` | T172 | T173 a T177 e todos os endpoints novos; T185 (se a matriz mudar); T238 |
| Conta `demo.doispapeis@clinicalstudy.test` | T177 | T184, T198, T237, T247 |
| `RegraConflitoDeHorario` e `ConflitoDeHorarioService` | T180 | T187 (aprovação), T182 (diálogo) |
| `HistoricoHorarioService.registrar` | T186 | T187, T221 (contagem de reagendadas) |
| `RetiradaService.registrar` com `solicitante = PARTICIPANTE` | Sprint 3 (T102) | T193 |
| `RegraDefinicaoAvaliacao` e `RegraValorNumerico` | T201 | T207 (correção), T214 (versão) |
| `DefinicaoAvaliacao` (tabela própria) | T199 | T213 (versões) |
| `FiltroDeAcompanhamento` | T221 | T222, T223, T225 |
| `EM_ESPERA` e `ListaEsperaService` | T227, T228 | T231, T233 |
| Aba **Solicitações** com ações por tipo (`acoesDaSolicitacao`) | Sprint 4 (T132) | T188, T194 |

## 11. Padrões de teste

- **Backend:** Mockito com `Clock` fixo para regras e serviços; `@SpringBootTest` + MockMvc com `TokenDeTeste` para endpoints (agora com a conta **e** os vínculos); helpers em `support/CenarioRecrutamento`, `CenarioSolicitacao` e `CenarioVisitaAgendada`, que ganham `comVinculo(...)` e `contaComDoisPapeis(...)`; concorrência sem `@Transactional`, com limpeza no `@AfterEach` (modelo: `AgendamentoConcorrenciaTest` e `DisparoSimultaneo`). O CI bloqueia abaixo de 80% das linhas de `domain` e `service`.
- **Web:** Vitest + Testing Library com `renderizarAba` e `erroHttp` (`src/test/ambiente.tsx`) e a API simulada com `vi.mock`. Toda tela cobre carregamento, vazio, erro e somente leitura **por papel**.
- **E2E web:** Playwright com `ApiE2E` montando a partida pela API, dados únicos por execução, `test.step` e `capturar`.
- **Mobile:** Jest (`jest-expo`, fuso fixo) + Testing Library, com mocks em `api/mocks`; Maestro para o E2E.

## 12. Ordem de integração

`T241` → `PBI-33 (I4)` → `PBI-34 (I3)` → `PBI-35 (I7)` → `PBI-36 (I5)` → `PBI-37 (I6)` → `PBI-38 (I1)` → `PBI-39 (I3)` → `PBI-40 (I5)` → `PBI-41 (I2)` → `PBI-42 (I1)` → `PBI-43 (I2)`. Cada Pull Request é revisado pelo dono do PBI seguinte. Um PBI só começa a integrar com o anterior 100% na `develop`; antes disso, o dono lê o código e prepara a branch.

## 13. Definition of Done

> Uma task ou PBI só é concluído quando: os critérios de aceitação estão atendidos e a funcionalidade é demonstrável com dados fictícios; os dados existentes foram preservados, com a estrutura adaptada quando necessário; as regras são validadas pela API, além das telas; o código foi revisado por outro integrante, passou no CI e entrou na main por Pull Request; há testes automatizados que passam e a cobertura de linhas do código de negócio do backend permanece em 80% ou mais; os fluxos afetados foram verificados e as funcionalidades anteriores continuam funcionando; nos requisitos com web e app, a integração entre os dois está concluída; o Swagger UI e o contrato YAML refletem os endpoints; dados de demonstração, documentação e capturas estão no repositório; e a nota de passagem de bastão foi entregue.

A **nota de passagem de bastão** fica em `docs/sprint5/bastao-pbi-NN.md`, com: o que entrou, como testar e o que o próximo dono vai reaproveitar.

---
[Índice dos documentos](README.md)
