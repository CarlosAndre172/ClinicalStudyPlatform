# Passagem de bastão — PBI-33 para PBI-34

**Projeto:** ClinicalStudyPB
**Release:** Release 3 (Sprint 5)
**Origem:** I4 — PBI-33, RF31 Vínculos e permissões por estudo (T171 a T177)
**Destino:** I3 — PBI-34, RF23 Duração das visitas e conflito de horários (T178 a T184)
**Data:** 27/12/2026

## 1. O que o PBI-33 entrega

- **Modelo** (T171): tabela `vinculos_estudo` (conta + estudo + papel `PESQUISADOR` ou `PARTICIPANTE`), sem CASCADE. A migration `V8_33_2` preencheu os vínculos do que já existia.
- **Autorização por estudo** (T172 e T173), em duas camadas:
  1. o perfil, no `@PreAuthorize(Permissoes.*)`, que responde 403;
  2. o vínculo no estudo, em `AutorizacaoPorEstudo.exigir(estudoId, Operacao)`, na primeira linha do método do controller. Sem papel de leitura, responde **404** "Estudo não encontrado". Com leitura mas sem a operação, responde **403**.
- **Gestão de vínculos** (T174): `GET`/`POST /api/usuarios/{id}/vinculos`, `DELETE /api/vinculos/{id}` e `GET /api/estudos/{id}/vinculos`, com as telas **Usuários > Vínculos** e **Resumo** do estudo.
- **Sessão com os vínculos** (T175): o login e o `/api/auth/me` devolvem `vinculos`.
  - Na web, as abas seguem o papel no estudo aberto.
  - O app aceita quem tem perfil participante ou um vínculo `PARTICIPANTE`.
- **Isolamento** (T176): `IsolamentoEntreEstudosTest` cobre cada um dos 50 endpoints de estudo.
  - Também ficou valendo que a conta desativada perde o acesso na requisição seguinte (401), pelo `SecurityConfig.somenteContaAtiva`.
- **Demonstração** (T177): `R__demo_33_papeis_por_estudo.sql`, com estudos `…3301` (A) e `…3302` (B) e a conta `demo.doispapeis@clinicalstudy.test`.
  - Senha `senha-de-teste`.
  - É pesquisadora no A e participante `CAND-001` no B, com visitas em D+3 e D+10.

## 2. Onde estão as coisas

| O quê | Onde |
|---|---|
| Matriz papel × operação e a lista de endpoints com o `estudoDe...` de cada um | `docs/sprint5/matriz-de-permissoes.md` |
| Camada 2 | `security/AutorizacaoPorEstudo.java` (`exigir`, `permite`, `estudoDa...`) e `security/Operacao.java` |
| Cenário de dois papéis para testes | `src/test/.../support/CenarioPapeisPorEstudo.java` (P pesquisadora no A e participante no B; Q participante do B; R pesquisador só do B) e `TokenDeTeste.doisPapeis` |
| Testes de isolamento (modelo) | `IsolamentoEntreEstudosTest` e o relatório `docs/testes/testes-t176.md` |
| E2E web | `web/ClinicalStudyPB/e2e/tests/papeis-por-estudo.spec.ts`, `pages/PapeisPage.ts` e `support/api.ts` (`contaComDoisPapeis`, `vincularPesquisador`) |
| Fluxo do app | `mobile/ClinicalStudyPB/.maestro/fluxo-papeis.yaml` |
| Capturas | `docs/imagens/sprint5/rf31-*.jpg` |

## 3. Como verificar a permissão por estudo em um endpoint novo

O PBI-34 acrescenta duração e conflito às visitas. Cada endpoint novo, ou que muda, segue estes passos:

1. **Camada 1:** anote o método com o `@PreAuthorize(Permissoes.X)` do perfil que pode chamá-lo.
2. **Camada 2:** na **primeira linha** do método, chame `autorizacao.exigir(estudoId, Operacao.Y)`.
   - Se o caminho não traz o estudo, use o `estudoDa...` do recurso. Por exemplo: `autorizacao.exigir(autorizacao.estudoDaVisitaPrevista(visitaId), Operacao.ESCREVER_PLANEJAMENTO)`.
   - O `estudoDa...` responde 404 para um id que não existe.
   - Se faltar um `estudoDa...` para o recurso novo, acrescente-o à `AutorizacaoPorEstudo` com uma projeção no repositório, sem carregar a entidade.
3. **Escolha da `Operacao`:**
   - leitura: `LER`;
   - visitas previstas e duração: `ESCREVER_PLANEJAMENTO`, que é do pesquisador;
   - agendamento e reagendamento: `ESCREVER_RECRUTAMENTO`, que é do coordenador;
   - resultados: `ESCREVER_RESULTADOS`;
   - decisão de reagendamento (PBI-35): `DECIDIR_REAGENDAMENTO`.
   - Se nenhuma servir, a mudança é na matriz (`permite`) **e** no `matriz-de-permissoes.md`, no mesmo PR.
4. **Listagens:** filtre por `autorizacao.estudosLegiveis()`. O valor `null` significa "todos", para o coordenador.
5. **Teste de isolamento**, no modelo da T176:
   - acrescente o endpoint ao `CenarioPapeisPorEstudo.catalogo()` e ao `AutorizacaoNosEndpointsTest.casos()`. O teste `catalogoIgualAoDaT173` falha se só um dos dois mudar;
   - com isso, o `IsolamentoEntreEstudosTest` já testa P no B, R no A e Q, com a fotografia do banco para provar que nada foi gravado;
   - se o endpoint precisa de um recurso que o `Recursos` não tem (por exemplo, um horário de visita), acrescente o marcador em `Recursos.resolver` e a consulta em `recursosDe`.
6. **Conflito entre estudos** (T180): a conta de dois papéis tem visita no B. O `R__demo_34` deve pôr nela a visita das 10:30 (seção 8 das convenções). O conflito é calculado sobre as visitas **da pessoa**, mas a resposta não pode revelar dados do outro estudo para quem não tem papel nele.

## 4. Estado da validação (27/12/2026)

| Verificação | Resultado |
|---|---|
| Backend (H2), branch da T177 | 1937 testes, 0 falhas |
| Backend (PostgreSQL 16, variáveis do job do CI) | rodado na T176; o job do CI de cada PR confirma |
| Web (Vitest) | 522 testes, 0 falhas |
| App (Jest) | 404 testes, 0 falhas |
| E2E web (Playwright) | suíte completa: 55 aprovados; `papeis-por-estudo` com `--repeat-each=3`: 3 de 3 |
| E2E mobile (Maestro) | **não executado**: o ambiente de desenvolvimento desta task não tem emulador Android. As capturas `rf31-app-*` vêm do mesmo app rodando no navegador (`expo start --web`) com a mesma conta e o mesmo backend. O workflow `e2e-mobile.yml` roda só o `e2e-release2.yaml`. |

## 5. Pendências transmitidas

1. Executar `maestro test .maestro/fluxo-papeis.yaml` no emulador e trocar as capturas `rf31-app-*` pelas do emulador. Se o time quiser no CI, acrescentar o fluxo ao passo do Maestro em `e2e-mobile.yml`.
2. Os PRs do PBI-33 estão empilhados (#2 a #7 e o da T177). Devem ser mesclados na `develop` nessa ordem.
3. Anotar nos YAMLs das Sprints 2 a 4 que as operações de estudo agora respondem 404 sem vínculo e 403 sem a operação. A regra já está no `openapi-sprint5.yaml` e na matriz.
