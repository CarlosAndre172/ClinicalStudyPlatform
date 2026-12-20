# Documentos de design da Sprint 5

Um documento por task, com **o que implementar, em qual arquivo, com quais regras, quais testes** e a lista numerada de requisitos (`RQ-Tnnn-NN`), mais a origem deles (seção 9: planejamento, sem paráfrase).

> **Comece pelas [convenções e o contrato compartilhado](00-convencoes-e-contrato-compartilhado.md).** Ali estão os ajustes em relação ao planejamento, as 15 operações novas, os DTOs, os códigos de erro, as migrations, os dados de demonstração e os pontos de encaixe.

- **77 tasks** (T171 a T247), **77 documentos**, **568 requisitos numerados**, 11 PBIs, 264 horas, de 15/12/2026 a 16/02/2027. Fonte: Planejamento da Sprint 5 (versionado em `docs/sprint5/` na T241).
- Legenda: ⬜ a implementar · 📋 entrega fora do código.

## Ajustes em relação ao planejamento (confirmar na T241)

A [seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê) explica os 26. Os que mais mudam o que se implementa:

- **O preenchimento dos vínculos é uma migration Java** (`V8_33_2`): não existe função de UUID comum ao PostgreSQL e ao H2 dos testes.
- **Toda conta pesquisadora recebe vínculo em todos os estudos existentes** (ajuste 3, **PO**): é o que "nenhuma conta perdeu acesso" exige, porque hoje qualquer pesquisador lê qualquer estudo.
- **Autorização em duas camadas**: perfil global (403, como hoje) e vínculo no estudo (404/403). O token não muda; o vínculo é consultado a cada requisição.
- **`Permissoes.PARTICIPANTE` e o login do app aceitam o vínculo**, senão a conta pesquisadora no A e participante no B seria recusada.
- **A retirada do participante mantém o caminho** `POST /api/me/estudos/{id}/pedido-retirada`, que agora efetiva; a solicitação nasce já `ATENDIDA`. PBI-36 **não tem migration**.
- **O pesquisador decide o reagendamento; o coordenador recebe 403** em atender e recusar, mas segue efetivando as retiradas legadas.
- **Duração de 1 a 1440 minutos**, término calculado (não gravado) e bloqueio **conta → participação → visita → solicitação** contra a sobreposição entre estudos.
- **Uma só operação de escrita de resultado**: o `PUT` existente aceita `justificativa` e grava a correção; o histórico é a única operação nova da correção.
- **A versão 1 de cada definição tem o id da própria definição**, o que permite as migrations de versões sem gerar UUID em SQL.

## Índice das tasks por PBI

### PBI-33 · RF31 Vínculos e permissões por estudo (I4 · Ter 15/12 a Qua 23/12 · 32h)

**Tasks:** T171 a T177

**Critério de aceite do PBI:** a mesma conta é pesquisadora no Estudo A e participante no Estudo B; o papel em um estudo não dá permissão em outro; como participante, a pessoa vê só os próprios dados; as restrições valem na API; a mesma credencial entra na web e no app; contas e vínculos existentes são preservados.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T171 | Modelo e migration dos vínculos por estudo | I4 | 5h | Qua 16/12 | T241 | ⬜ | [Design da T171](T171-modelo-e-migration-dos-vinculos-por-estudo.md) · 13 requisitos |
| T172 | Autorização por estudo na API | I4 | 4h | Qui 17/12 | T171 | ⬜ | [Design da T172](T172-autorizacao-por-estudo-na-api.md) · 10 requisitos |
| T173 | Aplicar a autorização em todos os endpoints de estudo | I4 | 6h | Sex 18/12 | T172 | ⬜ | [Design da T173](T173-aplicar-a-autorizacao-em-todos-os-endpoints-de-estudo.md) · 8 requisitos |
| T174 | Gestão de vínculos e contrato | I4 | 5h | Seg 21/12 | T172 | ⬜ | [Design da T174](T174-gestao-de-vinculos-e-contrato.md) · 10 requisitos |
| T175 | Web e app: entrada com mais de um papel | I4 | 5h | Ter 22/12 | T173, T174 | ⬜ | [Design da T175](T175-web-e-app-entrada-com-mais-de-um-papel.md) · 10 requisitos |
| T176 | Testes de isolamento entre estudos | I4 | 4h | Qua 23/12 | T173, T175 | ⬜ | [Design da T176](T176-testes-de-isolamento-entre-estudos.md) · 9 requisitos |
| T177 | E2E, demonstração e passagem de bastão | I4 | 3h | Qua 23/12 | T175, T176 | ⬜ | [Design da T177](T177-e2e-demonstracao-e-passagem-de-bastao.md) · 7 requisitos |

### PBI-34 · RF23 Duração das visitas e conflito de horários (I3 · Seg 28/12 a Qui 31/12 · 22h)

**Tasks:** T178 a T184

**Critério de aceite do PBI:** a duração é maior que zero; o conflito considera início e término; visitas canceladas não bloqueiam; uma visita pode começar quando outra termina; a API impede agendar ou reagendar com conflito.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T178 | Duração no modelo, migration e dados existentes | I3 | 3h | Seg 28/12 | T177 | ⬜ | [Design da T178](T178-duracao-no-modelo-migration-e-dados-existentes.md) · 10 requisitos |
| T179 | Duração no cadastro da visita prevista | I3 | 2h | Seg 28/12 | T178 | ⬜ | [Design da T179](T179-duracao-no-cadastro-da-visita-prevista.md) · 7 requisitos |
| T180 | Regra de conflito de horários | I3 | 5h | Ter 29/12 | T178 | ⬜ | [Design da T180](T180-regra-de-conflito-de-horarios.md) · 10 requisitos |
| T181 | Término e conflito nos endpoints e no Swagger | I3 | 3h | Qua 30/12 | T180 | ⬜ | [Design da T181](T181-termino-e-conflito-nos-endpoints-e-no-swagger.md) · 6 requisitos |
| T182 | Duração e conflito nas telas | I3 | 3h | Qua 30/12 | T181 | ⬜ | [Design da T182](T182-duracao-e-conflito-nas-telas.md) · 6 requisitos |
| T183 | Testes de fronteira e de concorrência | I3 | 4h | Qui 31/12 | T180, T182 | ⬜ | [Design da T183](T183-testes-de-fronteira-e-de-concorrencia.md) · 10 requisitos |
| T184 | E2E, demonstração e passagem de bastão | I3 | 2h | Qui 31/12 | T182, T183 | ⬜ | [Design da T184](T184-e2e-demonstracao-e-passagem-de-bastao.md) · 7 requisitos |

### PBI-35 · RF24 Decisão de reagendamento pelo pesquisador (I7 · Seg 04/01 a Sex 08/01 · 26h)

**Tasks:** T185 a T191

**Critério de aceite do PBI:** o horário original vale enquanto o pedido está pendente; a aprovação exige participante ativo e ausência de conflito; o horário anterior fica no histórico; a recusa exige justificativa; cada pedido recebe só uma decisão; o app mostra a decisão e o horário vigente.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T185 | Contrato e permissões da decisão | I7 | 3h | Seg 04/01 | T184 | ⬜ | [Design da T185](T185-contrato-e-permissoes-da-decisao.md) · 9 requisitos |
| T186 | Histórico de horários e migration | I7 | 5h | Ter 05/01 | T185 | ⬜ | [Design da T186](T186-historico-de-horarios-e-migration.md) · 8 requisitos |
| T187 | Regras de aprovação e recusa | I7 | 4h | Ter 05/01 | T186 | ⬜ | [Design da T187](T187-regras-de-aprovacao-e-recusa.md) · 8 requisitos |
| T188 | Aba Solicitações para o pesquisador | I7 | 4h | Qua 06/01 | T187 | ⬜ | [Design da T188](T188-aba-solicitacoes-para-o-pesquisador.md) · 8 requisitos |
| T189 | App: decisão e horário vigente | I7 | 4h | Qui 07/01 | T187 | ⬜ | [Design da T189](T189-app-decisao-e-horario-vigente.md) · 7 requisitos |
| T190 | Testes de backend, web e app | I7 | 4h | Sex 08/01 | T188, T189 | ⬜ | [Design da T190](T190-testes-de-backend-web-e-app.md) · 9 requisitos |
| T191 | E2E Web e Mobile e passagem de bastão | I7 | 2h | Sex 08/01 | T190 | ⬜ | [Design da T191](T191-e2e-web-e-mobile-e-passagem-de-bastao.md) · 7 requisitos |

### PBI-36 · RF25 Retirada voluntária efetivada pelo participante (I5 · Seg 11/01 a Qua 13/01 · 22h)

**Tasks:** T192 a T198

**Critério de aceite do PBI:** a confirmação efetiva a retirada sem aprovação; a data é automática; visitas futuras pendentes são canceladas; pedidos de reagendamento pendentes são encerrados; novos agendamentos ficam bloqueados; visitas anteriores e resultados continuam no histórico.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T192 | Contrato e transição dos pedidos pendentes | I5 | 2h | Seg 11/01 | T191 | ⬜ | [Design da T192](T192-contrato-e-transicao-dos-pedidos-pendentes.md) · 8 requisitos |
| T193 | Efetivação imediata em uma transação | I5 | 5h | Seg 11/01 | T192 | ⬜ | [Design da T193](T193-efetivacao-imediata-em-uma-transacao.md) · 7 requisitos |
| T194 | Ajuste do atendimento de retirada na web | I5 | 3h | Ter 12/01 | T193 | ⬜ | [Design da T194](T194-ajuste-do-atendimento-de-retirada-na-web.md) · 6 requisitos |
| T195 | App: confirmação que efetiva a retirada | I5 | 4h | Ter 12/01 | T193 | ⬜ | [Design da T195](T195-app-confirmacao-que-efetiva-a-retirada.md) · 8 requisitos |
| T196 | Histórico preservado | I5 | 2h | Qua 13/01 | T193 | ⬜ | [Design da T196](T196-historico-preservado.md) · 6 requisitos |
| T197 | Testes da retirada | I5 | 4h | Qua 13/01 | T194, T195, T196 | ⬜ | [Design da T197](T197-testes-da-retirada.md) · 8 requisitos |
| T198 | E2E, demonstração e passagem de bastão | I5 | 2h | Qua 13/01 | T197 | ⬜ | [Design da T198](T198-e2e-demonstracao-e-passagem-de-bastao.md) · 6 requisitos |

### PBI-37 · RF26 Avaliações numéricas com unidade e limites (I6 · Qui 14/01 a Ter 19/01 · 24h)

**Tasks:** T199 a T205

**Critério de aceite do PBI:** a configuração impede mínimo maior que máximo; campos obrigatórios são preenchidos; valores fora dos limites são recusados com mensagem clara; valores iguais aos limites são aceitos; resultados existentes continuam consultáveis; definições com resultados não são alteradas diretamente.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T199 | Modelo e migration da definição de avaliação | I6 | 3h | Qui 14/01 | T198 | ⬜ | [Design da T199](T199-modelo-e-migration-da-definicao-de-avaliacao.md) · 8 requisitos |
| T200 | Contrato e endpoints da configuração | I6 | 3h | Qui 14/01 | T199 | ⬜ | [Design da T200](T200-contrato-e-endpoints-da-configuracao.md) · 9 requisitos |
| T201 | Regras de configuração e de validação do resultado | I6 | 5h | Sex 15/01 | T200 | ⬜ | [Design da T201](T201-regras-de-configuracao-e-de-validacao-do-resultado.md) · 14 requisitos |
| T202 | Tela de configuração da avaliação | I6 | 3h | Seg 18/01 | T200 | ⬜ | [Design da T202](T202-tela-de-configuracao-da-avaliacao.md) · 8 requisitos |
| T203 | Registro de resultados com a definição | I6 | 4h | Seg 18/01 | T201 | ⬜ | [Design da T203](T203-registro-de-resultados-com-a-definicao.md) · 10 requisitos |
| T204 | Testes de configuração e de limites | I6 | 4h | Ter 19/01 | T201, T202, T203 | ⬜ | [Design da T204](T204-testes-de-configuracao-e-de-limites.md) · 8 requisitos |
| T205 | E2E, demonstração e passagem de bastão | I6 | 2h | Ter 19/01 | T204 | ⬜ | [Design da T205](T205-e2e-demonstracao-e-passagem-de-bastao.md) · 5 requisitos |

### PBI-38 · RF27 Correção de resultados com histórico (I1 · Qua 20/01 a Sex 22/01 · 20h)

**Tasks:** T206 a T212

**Critério de aceite do PBI:** só usuários autorizados corrigem; a justificativa é obrigatória; cada alteração registra valor anterior, novo valor, autor e data; o novo valor respeita as regras da avaliação; a consulta mostra o valor atual e permite ver o histórico.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T206 | Modelo e migration do histórico de correções | I1 | 2h | Qua 20/01 | T205 | ⬜ | [Design da T206](T206-modelo-e-migration-do-historico-de-correcoes.md) · 7 requisitos |
| T207 | Regra de correção | I1 | 4h | Qua 20/01 | T206 | ⬜ | [Design da T207](T207-regra-de-correcao.md) · 9 requisitos |
| T208 | Endpoints, autorização e Swagger | I1 | 3h | Qui 21/01 | T207 | ⬜ | [Design da T208](T208-endpoints-autorizacao-e-swagger.md) · 7 requisitos |
| T209 | Telas de correção e de histórico | I1 | 4h | Qui 21/01 | T208 | ⬜ | [Design da T209](T209-telas-de-correcao-e-de-historico.md) · 6 requisitos |
| T210 | Permissões nas consultas | I1 | 2h | Sex 22/01 | T208 | ⬜ | [Design da T210](T210-permissoes-nas-consultas.md) · 5 requisitos |
| T211 | Testes da correção | I1 | 3h | Sex 22/01 | T209, T210 | ⬜ | [Design da T211](T211-testes-da-correcao.md) · 7 requisitos |
| T212 | E2E, demonstração e passagem de bastão | I1 | 2h | Sex 22/01 | T211 | ⬜ | [Design da T212](T212-e2e-demonstracao-e-passagem-de-bastao.md) · 5 requisitos |

### PBI-39 · RF30 Versões das definições de avaliação (I3 · Seg 25/01 a Qui 28/01 · 24h)

**Tasks:** T213 a T219

**Critério de aceite do PBI:** uma definição já utilizada evolui por nova versão; versões anteriores ficam inalteradas; cada resultado identifica a versão; novos resultados usam a versão vigente; consultas históricas mostram a unidade e os limites da versão original; correções respeitam essa versão.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T213 | Modelo de versões e migration | I3 | 5h | Seg 25/01 | T212 | ⬜ | [Design da T213](T213-modelo-de-versoes-e-migration.md) · 9 requisitos |
| T214 | Criação de versão e versão vigente | I3 | 4h | Ter 26/01 | T213 | ⬜ | [Design da T214](T214-criacao-de-versao-e-versao-vigente.md) · 10 requisitos |
| T215 | Endpoints e contrato das versões | I3 | 3h | Ter 26/01 | T214 | ⬜ | [Design da T215](T215-endpoints-e-contrato-das-versoes.md) · 5 requisitos |
| T216 | Telas de versões | I3 | 4h | Qua 27/01 | T215 | ⬜ | [Design da T216](T216-telas-de-versoes.md) · 6 requisitos |
| T217 | Correções e consultas na versão original | I3 | 2h | Qua 27/01 | T214, T216 | ⬜ | [Design da T217](T217-correcoes-e-consultas-na-versao-original.md) · 5 requisitos |
| T218 | Testes de versionamento e migração | I3 | 4h | Qui 28/01 | T216, T217 | ⬜ | [Design da T218](T218-testes-de-versionamento-e-migracao.md) · 4 requisitos |
| T219 | E2E, demonstração e passagem de bastão | I3 | 2h | Qui 28/01 | T218 | ⬜ | [Design da T219](T219-e2e-demonstracao-e-passagem-de-bastao.md) · 5 requisitos |

### PBI-40 · RF28 Painel e relatório com filtros consistentes (I5 · Sex 29/01 a Qua 03/02 · 24h)

**Tasks:** T220 a T226

**Critério de aceite do PBI:** painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T220 | Definição dos filtros e indicadores | I5 | 2h | Sex 29/01 | T219 | ⬜ | [Design da T220](T220-definicao-dos-filtros-e-indicadores.md) · 10 requisitos |
| T221 | Consultas compartilhadas com filtros | I5 | 5h | Sex 29/01 | T220 | ⬜ | [Design da T221](T221-consultas-compartilhadas-com-filtros.md) · 9 requisitos |
| T222 | Endpoints, exportação CSV e Swagger | I5 | 3h | Seg 01/02 | T221 | ⬜ | [Design da T222](T222-endpoints-exportacao-csv-e-swagger.md) · 6 requisitos |
| T223 | Filtros no painel e no relatório | I5 | 5h | Ter 02/02 | T222 | ⬜ | [Design da T223](T223-filtros-no-painel-e-no-relatorio.md) · 6 requisitos |
| T224 | Impressão e listas ligadas | I5 | 3h | Ter 02/02 | T223 | ⬜ | [Design da T224](T224-impressao-e-listas-ligadas.md) · 5 requisitos |
| T225 | Testes de consistência | I5 | 4h | Qua 03/02 | T221, T223 | ⬜ | [Design da T225](T225-testes-de-consistencia.md) · 6 requisitos |
| T226 | E2E, demonstração e passagem de bastão | I5 | 2h | Qua 03/02 | T225 | ⬜ | [Design da T226](T226-e2e-demonstracao-e-passagem-de-bastao.md) · 5 requisitos |

### PBI-41 · RF29 Lista de espera (I2 · Qui 04/02 a Qua 10/02 · 24h)

**Tasks:** T227 a T233

**Critério de aceite do PBI:** a entrada exige elegibilidade e consentimento; a lista é ordenada pela data de entrada; a inclusão é feita por usuário autorizado, na ordem; antes de incluir, o sistema verifica de novo as pré-condições do RF11; o candidato mantém o cadastro ao mudar de situação.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T227 | Modelo, migration e situação na lista | I2 | 4h | Qui 04/02 | T226 | ⬜ | [Design da T227](T227-modelo-migration-e-situacao-na-lista.md) · 9 requisitos |
| T228 | Regras de entrada, ordem e inclusão | I2 | 5h | Qui 04/02 | T227 | ⬜ | [Design da T228](T228-regras-de-entrada-ordem-e-inclusao.md) · 12 requisitos |
| T229 | Endpoints, permissões e Swagger | I2 | 3h | Sex 05/02 | T228 | ⬜ | [Design da T229](T229-endpoints-permissoes-e-swagger.md) · 7 requisitos |
| T230 | Telas da lista de espera | I2 | 4h | Sex 05/02 | T229 | ⬜ | [Design da T230](T230-telas-da-lista-de-espera.md) · 6 requisitos |
| T231 | Aumento de limite e painel | I2 | 2h | Qua 10/02 | T228 | ⬜ | [Design da T231](T231-aumento-de-limite-e-painel.md) · 7 requisitos |
| T232 | Testes da lista | I2 | 4h | Qua 10/02 | T230, T231 | ⬜ | [Design da T232](T232-testes-da-lista.md) · 6 requisitos |
| T233 | E2E, demonstração e congelamento de funcionalidades | I2 | 2h | Qua 10/02 | T232 | ⬜ | [Design da T233](T233-e2e-demonstracao-e-congelamento-de-funcionalidades.md) · 7 requisitos |

### PBI-42 · Qualidade, regressão e preparação da entrega (I1 · Qui 11/02 a Sex 12/02 · 24h)

**Tasks:** T234 a T240

**Critério de aceite do PBI:** RF01 a RF31 passam na regressão; a migração preserva os dados de um banco da Release 2; há E2E na web e no app; a cobertura de linhas do código de negócio do backend está em 80% ou mais; o sistema sobe em clone limpo; os defeitos críticos estão corrigidos.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T234 | Dados de demonstração consolidados | I1 | 3h | Qui 11/02 | T233 | ⬜ | [Design da T234](T234-dados-de-demonstracao-consolidados.md) · 7 requisitos |
| T235 | Migração a partir da Release 2 | I1 | 5h | Qui 11/02 | T233 | ⬜ | [Design da T235](T235-migracao-a-partir-da-release-2.md) · 8 requisitos |
| T236 | Suíte E2E Web de regressão | I1 | 3h | Qui 11/02 | T234 | ⬜ | [Design da T236](T236-suite-e2e-web-de-regressao.md) · 7 requisitos |
| T237 | E2E Mobile no CI | I1 | 3h | Qui 11/02 | T234 | ⬜ | [Design da T237](T237-e2e-mobile-no-ci.md) · 7 requisitos |
| T238 | Cobertura, permissões e clone limpo | I1 | 3h | Sex 12/02 | T236 | ⬜ | [Design da T238](T238-cobertura-permissoes-e-clone-limpo.md) · 7 requisitos |
| T239 | Triagem e correção de defeitos | I1 | 5h | Sex 12/02 | T235, T236, T237 | ⬜ | [Design da T239](T239-triagem-e-correcao-de-defeitos.md) · 6 requisitos |
| T240 | Relatório de testes e passagem de bastão | I1 | 2h | Sex 12/02 | T238, T239 | ⬜ | [Design da T240](T240-relatorio-de-testes-e-passagem-de-bastao.md) · 4 requisitos |

### PBI-43 · Planning, acompanhamento e entrega (I2 · Ter 15/12 (Planning) e Seg 15/02 a Ter 16/02 · 22h)

**Tasks:** T241 a T247

**Critério de aceite do PBI:** a Sprint foi planejada e acompanhada no Azure Boards; README principal e README da entrega completos; diagramas atualizados; tag e GitHub Release criadas; apresentação ensaiada.

| Task | Título | Resp. | Horas | Prazo | Depende de | Situação | Documento de design |
|---|---|---|---|---|---|---|---|
| T241 | Planning: validar regras e cadastrar a Sprint 5 | I2 | 3h | Ter 15/12 | Nenhuma | 📋 | [Design da T241](T241-planning-validar-regras-e-cadastrar-a-sprint-5.md) · 8 requisitos |
| T242 | Checkpoints e acompanhamento | I2 | 3h | Sex 29/01 | T241 | 📋 | [Design da T242](T242-checkpoints-e-acompanhamento.md) · 5 requisitos |
| T243 | Diagramas atualizados | I2 | 3h | Seg 15/02 | T240 | ⬜ | [Design da T243](T243-diagramas-atualizados.md) · 8 requisitos |
| T244 | README principal | I2 | 3h | Seg 15/02 | T243 | ⬜ | [Design da T244](T244-readme-principal.md) · 6 requisitos |
| T245 | README da entrega e processo de desenvolvimento | I2 | 5h | Seg 15/02 | T244 | ⬜ | [Design da T245](T245-readme-da-entrega-e-processo-de-desenvolvimento.md) · 5 requisitos |
| T246 | Tag release3 e GitHub Release | I2 | 2h | Ter 16/02 | T245 | 📋 | [Design da T246](T246-tag-release3-e-github-release.md) · 4 requisitos |
| T247 | Roteiro, ensaio e apresentação | I2 | 3h | Ter 16/02 | T246 | 📋 | [Design da T247](T247-roteiro-ensaio-e-apresentacao.md) · 5 requisitos |

## Calendário de prazos por dia

A Sprint inteira é o caminho crítico. A quarta 10/02 é o congelamento de funcionalidades e a sexta 12/02 às 18h é o congelamento de código. Não há janelas em fim de semana; 24 e 25/12, 01/01 e 08 e 09/02 ficam sem tasks.

| Dia | Marco do dia | Tasks que devem estar concluídas |
|---|---|---|
| Ter 15/12 | Sprint Planning; início do PBI-33 | T241 |
| Qua 16/12 | PBI-33 · RF31 vínculos | T171 |
| Qui 17/12 | PBI-33 · RF31 vínculos | T172 |
| Sex 18/12 | PBI-33 · RF31 vínculos | T173 |
| Seg 21/12 | PBI-33 · RF31 vínculos | T174 |
| Ter 22/12 | PBI-33 · RF31 vínculos | T175 |
| Qua 23/12 | PBI-33 concluído; bastão I4 → I3 | T176, T177 |
| Seg 28/12 | PBI-34 · RF23 duração e conflito | T178, T179 |
| Ter 29/12 | PBI-34 · RF23 duração e conflito | T180 |
| Qua 30/12 | PBI-34 · RF23 duração e conflito | T181, T182 |
| Qui 31/12 | PBI-34 concluído; bastão I3 → I7 | T183, T184 |
| Seg 04/01 | PBI-35 · RF24 reagendamento | T185 |
| Ter 05/01 | PBI-35 · RF24 reagendamento | T186, T187 |
| Qua 06/01 | PBI-35 · RF24 reagendamento | T188 |
| Qui 07/01 | PBI-35 · RF24 reagendamento | T189 |
| Sex 08/01 | PBI-35 concluído; checkpoint; bastão I7 → I5 | T190, T191 |
| Seg 11/01 | PBI-36 · RF25 retirada | T192, T193 |
| Ter 12/01 | PBI-36 · RF25 retirada | T194, T195 |
| Qua 13/01 | PBI-36 concluído; bastão I5 → I6 | T196, T197, T198 |
| Qui 14/01 | PBI-37 · RF26 avaliações numéricas | T199, T200 |
| Sex 15/01 | PBI-37 · RF26 avaliações numéricas | T201 |
| Seg 18/01 | PBI-37 · RF26 avaliações numéricas | T202, T203 |
| Ter 19/01 | PBI-37 concluído; bastão I6 → I1 | T204, T205 |
| Qua 20/01 | PBI-38 · RF27 correção | T206, T207 |
| Qui 21/01 | PBI-38 · RF27 correção | T208, T209 |
| Sex 22/01 | PBI-38 concluído; bastão I1 → I3 | T210, T211, T212 |
| Seg 25/01 | PBI-39 · RF30 versões | T213 |
| Ter 26/01 | PBI-39 · RF30 versões | T214, T215 |
| Qua 27/01 | PBI-39 · RF30 versões | T216, T217 |
| Qui 28/01 | PBI-39 concluído; bastão I3 → I5 | T218, T219 |
| Sex 29/01 | Início do PBI-40; checkpoint | T220, T221, T242 |
| Seg 01/02 | PBI-40 · RF28 painel e relatório | T222 |
| Ter 02/02 | PBI-40 · RF28 painel e relatório | T223, T224 |
| Qua 03/02 | PBI-40 concluído; bastão I5 → I2 | T225, T226 |
| Qui 04/02 | PBI-41 · RF29 lista de espera | T227, T228 |
| Sex 05/02 | PBI-41 · RF29 lista de espera | T229, T230 |
| Qua 10/02 | Congelamento de funcionalidades; bastão I2 → I1 | T231, T232, T233 |
| Qui 11/02 | PBI-42 · Qualidade | T234, T235, T236, T237 |
| Sex 12/02 | Congelamento de código às 18h; bastão I1 → I2 | T238, T239, T240 |
| Seg 15/02 | PBI-43 · Entrega | T243, T244, T245 |
| Ter 16/02 | Entrega, apresentação, Review e Retrospectiva | T246, T247 |

## Passagens de bastão

| Passagem | Quando | O que o próximo dono recebe |
|---|---|---|
| I2 → I4 | Ter 15/12 | Regras validadas, Sprint cadastrada no Azure Boards e carry-over levantado (T241) |
| I4 → I3 | Qua 23/12 | Permissão por estudo, matriz de permissões e conta de demonstração com dois papéis (T172, T177) |
| I3 → I7 | Qui 31/12 | Duração das visitas e regra de conflito (T180) |
| I7 → I5 | Sex 08/01 | Decisão de reagendamento e histórico de horários (T186, T187) |
| I5 → I6 | Qua 13/01 | Retirada imediata e histórico preservado (T193, T196) |
| I6 → I1 | Ter 19/01 | Definição de avaliação e validação de valores (T201) |
| I1 → I3 | Sex 22/01 | Correção com histórico (T207) |
| I3 → I5 | Qui 28/01 | Versões ligadas aos resultados (T213, T214) |
| I5 → I2 | Qua 03/02 | Painel e relatório com filtros (T221) |
| I2 → I1 | Qua 10/02 | RF23 a RF31 na main: congelamento de funcionalidades (T233) |
| I1 → I2 | Sex 12/02 | Relatório de testes, problemas conhecidos e commit candidato: congelamento de código (T240) |

## Ordem de corte (se a capacidade real for menor)

Se a capacidade real for menor, a ordem de corte é de detalhes, não de requisitos: primeiro os links do painel para listas filtradas (parte da T224), depois a automação da verificação de migração no CI (parte da T235, mantendo a conferência manual) e o E2E Mobile no CI (T237, mantendo a execução local). RF23 a RF31 e a entrega não devem ser cortados, porque são o backlog da Sprint.

## Como usar estes documentos

1. Leia as convenções e depois o documento da sua task, na ordem das dependências.
2. Implemente cada `RQ` e marque os critérios de aceite no Pull Request.
3. Se algo do contrato mudar, altere as convenções no mesmo Pull Request.
4. Ao terminar o PBI, escreva a nota `docs/sprint5/bastao-pbi-NN.md`.
