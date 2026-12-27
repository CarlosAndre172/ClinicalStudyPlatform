# Testes da T176 · Isolamento entre estudos (RF31)

> Guia: [T176](../design/sprint5/T176-testes-de-isolamento-entre-estudos.md) · Matriz: [matriz-de-permissoes](../sprint5/matriz-de-permissoes.md)
> Branch: `feat/T176-testes-rf31`, criada sobre a `feat/T175-entrada-com-mais-de-um-papel` (T171 a T175 ainda não estão na `develop`).

## 1. Resultado

| Verificação | Antes da T176 | Depois |
|---|---|---|
| Backend `./mvnw test` (H2) | 1824 testes | **1929 testes, 0 falhas, 0 erros** |
| Backend no PostgreSQL 16 (variáveis do job `Backend (testes no PostgreSQL)`) | não rodado | 1929 testes: 1 falha na primeira rodada (`RegrasDeContaIntegrationTest`, seção 4), corrigida; a classe e a `IsolamentoEntreEstudosTest` rodadas de novo no PostgreSQL: 0 falhas |
| Web `npm test` | 501 testes | **522 testes, 0 falhas**; `tsc -b` e `eslint src` sem erros |
| App `npx jest` | 402 testes | **404 testes, 0 falhas**; `tsc --noEmit` e `eslint src` sem erros |
| Cobertura de `AutorizacaoPorEstudo` (JaCoCo) | 58/64 linhas | **64/64 linhas (100%)** |

O resultado do PostgreSQL no CI fica anexado ao Pull Request (RQ-T176-09).

## 2. Cenário (`support/CenarioPapeisPorEstudo`, RQ-T176-01)

Sobre todos os dados de demonstração (`db/demo/R__*.sql`, na ordem do Flyway):

| Conta | Perfil | Estudo A (2601) | Estudo B (1901) |
|---|---|---|---|
| **P** `dois.papeis.t176@` | PESQUISADOR | PESQUISADOR | PARTICIPANTE, dona da participação 2021 (3 visitas, 1 resultado) |
| **Q** `participante@` (seed) | PARTICIPANTE | — | PARTICIPANTE (participação 1921) |
| **R** `pesquisador.so.b.t176@` | PESQUISADOR | — | PESQUISADOR |
| coordenador (seed) | COORDENADOR | global | global |

O B não tem solicitação no seed; o cenário cria um pedido de reagendamento de Q. `TokenDeTeste.doisPapeis` faz o login real de P.

## 3. Matriz de isolamento (`IsolamentoEntreEstudosTest`, 105 testes)

O catálogo tem os **50 endpoints da T173**; o teste `catalogoIgualAoDaT173` compara método, caminho e operação com o `AutorizacaoNosEndpointsTest`, para um endpoint novo não ficar sem teste.

| Quem | Onde | LER (24) | ESCREVER_PLANEJAMENTO (12) e RESULTADOS (1) | ESCREVER_RECRUTAMENTO (13) | RQ |
|---|---|---|---|---|---|
| P | A (controle) | passa pelas duas camadas | — | — | 02 |
| R | B (controle) | passa pelas duas camadas | — | — | 02 |
| P | B | 404 "Estudo não encontrado: B" | 404 e **não grava** | 403 (camada 1: perfil PESQUISADOR) e **não grava** | 02 |
| R | A | 404 "Estudo não encontrado: A" | 404 e **não grava** | 403 e **não grava** | 02 |
| Q | B | 403 | 403 e **não grava** | 403 e **não grava** | 04 |

"Não grava": fotografia de todas as tabelas (menos `flyway_schema_history`) antes e depois da requisição, depois de `EntityManager.flush()`.

Outros testes da classe:

| Teste | O que prova | RQ |
|---|---|---|
| `participanteSoLeOsProprios` | `/api/me/estudos` de P traz só o B; `/api/me/estudos/A` 404; histórico e próximas visitas só da participação de P; confirmar presença e pedir reagendamento na visita de Q dão 404 e não gravam; Q não vê a participação de P; P não lê o B pela API de estudos | 03 |
| `vinculoRemovido` | o vínculo apagado vale na requisição seguinte, com o mesmo token (P no A e R no B passam a 404; a lista de R fica vazia) | 05 |
| `contaDesativada` | conta desativada recebe 401 na requisição seguinte, com o mesmo token, em `/api/estudos`, `/api/me` e `/api/auth/me`; as outras contas seguem normais | 05 |
| `perfisGlobais` | coordenador lê candidatos e cria candidato nos dois estudos; administrador recebe 403 em estudos | 06 |

**Verificação de sensibilidade:** troquei temporariamente a matriz da `AutorizacaoPorEstudo` para deixar quem não tem papel ler e escrever planejamento. A classe falhou em **39 dos 105** testes (37 endpoints, mais `participanteSoLeOsProprios` e `vinculoRemovido`). Os 13 de escrita de recrutamento continuam recusados pela camada 1. O arquivo foi restaurado e o `git diff` dele ficou vazio.

## 4. Mudança de código e ajuste de regressão (RQ-T176-05 e 08)

| Item | Motivo |
|---|---|
| `SecurityConfig.somenteContaAtiva` + `UsuarioRepository.existsByIdAndAtivoTrue` | O token é stateless: antes da T176 a conta desativada seguia usando o token até ele expirar, e o RQ-T176-05 pede a perda do acesso na requisição seguinte. Agora cada requisição autenticada confere se a conta do `sub` existe e está ativa; senão, 401 (o mesmo de um token inválido). |
| `RegrasDeContaIntegrationTest.ultimoAdministradorAtivoEProtegido` (ajustado) | O teste usava o token de um administrador **desativado** para chegar à regra "deve existir ao menos um administrador ativo". Com a mudança acima esse token recebe 401 (o teste agora confere isso) e a regra é conferida direto no `UsuarioService`, sem solicitante, que é o caso em que só o serviço sabe quem é o último administrador. A regra não mudou. |
| `AuthenticationIntegrationTest.tokenDeContaInexistenteRetorna401` (novo) | Token bem assinado de conta inexistente ou com `sub` que não é id de conta: 401. |
| `AutorizacaoPorEstudoTest` (2 testes novos) | Contexto sem autenticação, nome que não é id e estudo nulo dão `NENHUM`; na matriz, administrador, participante e `NENHUM` não fazem nenhuma operação. Levam a classe a 100% das linhas. |

Nenhum outro teste das Sprints 1 a 4 precisou de ajuste: os que presumiam perfil único já tinham sido ajustados nas T172 a T175 (registrados nos respectivos Pull Requests).

## 5. Componentes (RQ-T176-07)

| Arquivo | Testes |
|---|---|
| web `src/routes/router.test.tsx` (novo, 18) | menu pelo perfil (dois papéis: Início e Estudos; administrador e coordenador sem mudança); no A a conta abre a aba do pesquisador e a de Candidatos fica fechada; no B (404 da API) as seis abas pela URL direta mostram a nota "você participa pelo aplicativo", sem abas; se a API devolvesse o B, o papel de participante não abriria aba nem "Editar dados"; coordenador abre as abas nos dois estudos sem vínculo; pesquisador sem papel recebe o pedido de vínculo; administrador em estudo, perfil participante em `/estudos` e pesquisador em `/usuarios` recebem "Acesso negado" sem chamar a API |
| web `EstudoDetalhePage.test.tsx` (+1) | abas e "Editar dados" por papel no mesmo estudo: pesquisadora e coordenador |
| app `sessao.test.tsx` (+2, além dos 2 da T175) | a sessão da conta de dois papéis sobrevive à reabertura do app; sem o vínculo PARTICIPANTE, a reabertura descarta o token |
