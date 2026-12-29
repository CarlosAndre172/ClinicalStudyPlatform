# Testes da T183 · Fronteiras e concorrência (RF23)

> Guia: [T183](../design/sprint5/T183-testes-de-fronteira-e-de-concorrencia.md)
> Base: `a1fc05722f7ea9a5e3eb9935c2d471b9df7346f4` (T182).
> Dados exclusivamente fictícios.

## 1. Fronteiras — etapa 1

| Requisito | Cenários | Testes |
|---|---|---|
| RQ-T183-01 | Início igual ao término anterior e término igual ao início anterior (201); início um minuto antes do término (409); intervalos de um minuto | `RegraConflitoDeHorarioTest`, `AgendamentoConflitoEndpointTest` |
| RQ-T183-02 | Cancelada não bloqueia; realizada e ausente bloqueiam o intervalo agendado | `RegraConflitoDeHorarioTest`, `AgendamentoConflitoEndpointTest` |
| RQ-T183-03 | Intervalo contido, que contém e idêntico (409) | `RegraConflitoDeHorarioTest`, `AgendamentoConflitoEndpointTest` |

Os casos de sucesso conferem o horário inicial, o término, a duração e o registro persistido; os de conflito conferem o contrato de erro e que a visita original permanece no banco sem novo agendamento. Os desfechos são preparados diretamente no banco, com campos exigidos pelas constraints, para isolar a regra RF23 da operação de registro de desfecho (RF13).

### Execução

A partir de `backend/ClinicalStudyPB`, usando o banco configurado para testes:

```cmd
mvnw.cmd -B -Dtest=RegraConflitoDeHorarioTest,AgendamentoConflitoEndpointTest test
```

Resultado desta etapa (Windows, 29/12/2026, banco H2 em memória): **38 testes aprovados, 0 falhas, 0 erros e 0 ignorados**, com `BUILD SUCCESS`.

| Classe | Testes aprovados |
|---|---:|
| `RegraConflitoDeHorarioTest` | 27 |
| `AgendamentoConflitoEndpointTest` | 11 |

## 2. Integração — etapa 2

| Requisito | Cenários | Testes |
|---|---|---|
| RQ-T183-04 | Mesma conta em estudos diferentes recebe 409 com os detalhes autorizados do conflito; pessoas sem conta em participações distintas podem ocupar o mesmo horário; a própria participação sem conta continua protegida | `AgendamentoConflitoEndpointTest`, `ConflitoDeHorarioRepositoryTest` |
| RQ-T183-05 | Reagendar sobre o próprio intervalo é aceito (200), preserva o id e a duração; ignorar essa visita não ignora outra sobreposição | `AgendamentoConflitoEndpointTest`, `ConflitoDeHorarioServiceTest` |
| RQ-T183-06 | Atender um pedido com conflito dá 409; pedido segue pendente e as linhas da solicitação e da visita permanecem inalteradas | `AgendamentoConflitoEndpointTest` |

Os testes preexistentes do serviço e do repositório verificam também a mensagem genérica sem detalhes quando o estudo em conflito não pode ser lido (RF31).

### Execução

```cmd
mvnw.cmd -B -Dtest=RegraConflitoDeHorarioTest,AgendamentoConflitoEndpointTest,ConflitoDeHorarioServiceTest,ConflitoDeHorarioRepositoryTest test
```

Resultado desta etapa (Windows, 29/12/2026, H2): **54 testes aprovados, 0 falhas, 0 erros e 0 ignorados**, com `BUILD SUCCESS`. A contagem inclui os testes da etapa 1.

| Classe | Testes aprovados |
|---|---:|
| `RegraConflitoDeHorarioTest` | 27 |
| `AgendamentoConflitoEndpointTest` | 15 |
| `ConflitoDeHorarioServiceTest` | 8 |
| `ConflitoDeHorarioRepositoryTest` | 4 |

## 3. Concorrência — etapa 3

| Requisito | Cenários em `AgendamentoConflitoConcorrenciaTest` |
|---|---|
| RQ-T183-07 | Duas requisições para visitas previstas distintas da mesma participação, com e sem conta: um 201 e um 409 `CONFLITO_DE_HORARIO` |
| RQ-T183-08 | Duas requisições em estudos diferentes com a mesma conta: um 201 e um 409 `CONFLITO_DE_HORARIO` |
| RQ-T183-09 | 50 rodadas simultâneas de POST e PUT para o mesmo horário: 25 sem conta na mesma participação e 25 com conta em estudos distintos. Exige 201/409 ou 409/200, sem 5xx, timeout ou sobreposição; conserva a visita original quando o PUT perde |

A classe usa o helper existente `DisparoSimultaneo`, que aguarda as duas threads estarem prontas antes da largada e impõe limite de espera. Não há transação envolvendo o teste; cada operação HTTP conclui sua própria transação. O cenário cria dados únicos por execução e realiza a limpeza após cada teste/repetição. Foi estendido `CenarioSolicitacao` (já responsável pela limpeza completa e por criar a mesma conta em estudos diferentes) para preparar a participação sem conta e visitas previstas com duração.

Além dos códigos HTTP e internos, cada disputa verifica as linhas realmente persistidas: id, participação, visita prevista, horário e duração da vencedora; o erro aponta a visita vencedora; a consulta independente verifica todos os pares de intervalos. Nos RQ-T183-07/08 também há uma visita anterior adjacente para verificar que o agendamento livre permanece intacto.

### Execução no PostgreSQL

O CI executa esta classe no job `Backend (testes no PostgreSQL)`, com PostgreSQL 16 e as mesmas migrations. Para reproduzir localmente, use um banco exclusivamente de testes (exemplo de porta dedicada no Windows), configurando as mesmas variáveis do CI:

```cmd
docker run --name clinicalstudypb-t183-test -e POSTGRES_DB=clinicalstudypb_test -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 127.0.0.1:55483:5432 -d postgres:16
docker exec clinicalstudypb-t183-test pg_isready -U postgres -d clinicalstudypb_test
set "SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55483/clinicalstudypb_test"
set "SPRING_DATASOURCE_USERNAME=postgres"
set "SPRING_DATASOURCE_PASSWORD=postgres"
set "SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver"
mvnw.cmd -B -Dtest=AgendamentoConflitoConcorrenciaTest,AgendamentoConcorrenciaTest,RegraConflitoDeHorarioTest,AgendamentoConflitoEndpointTest,ConflitoDeHorarioServiceTest,ConflitoDeHorarioRepositoryTest test
```

O comando Maven deve ser executado a partir de `backend/ClinicalStudyPB`, após o banco aceitar conexões. Se o contêiner já existir com a configuração indicada, use `docker start clinicalstudypb-t183-test` em vez de criá-lo novamente.

Resultado desta etapa (Windows, 29/12/2026, PostgreSQL **16.16** no contêiner dedicado): **110 testes aprovados, 0 falhas, 0 erros e 0 ignorados**, com `BUILD SUCCESS`. O log do Flyway confirmou a URL `jdbc:postgresql://localhost:55483/clinicalstudypb_test` e a versão do PostgreSQL; as 14 migrations foram aplicadas. A classe nova executou as 53 instâncias em 17,75 s, incluindo as 50 rodadas do RQ-T183-09.

| Classe | Testes aprovados |
|---|---:|
| `AgendamentoConflitoConcorrenciaTest` | 53 |
| `AgendamentoConcorrenciaTest` | 3 |
| `AgendamentoConflitoEndpointTest` | 15 |
| `ConflitoDeHorarioRepositoryTest` | 4 |
| `ConflitoDeHorarioServiceTest` | 8 |
| `RegraConflitoDeHorarioTest` | 27 |

A contagem inclui a suíte focada das etapas anteriores; não representa a regressão completa do backend.

## 4. Componentes Web e Mobile — etapa 4

| Requisito | Cobertura |
|---|---|
| RQ-T183-10 (Web) | `FormularioDataHora.test.tsx`: preservação dos campos durante o envio e após erro, foco e associação acessível ao alerta, nova tentativa e atualização da prévia após corrigir data ou hora |
| RQ-T183-10 (Web) | `AgendamentoParticipantePage.test.tsx`: 409 detalhado com visita e estudo, e conflito restrito no reagendamento sem exposição de informações, com preservação dos dados |
| RQ-T183-10 (Mobile) | `detalhe-visita-acoes.test.tsx`: exibição do término nos limites de 1 e 1440 minutos, incluindo virada de dia/ano e fuso da API; reaproveita os casos da T182 de atualização após retorno ao foco |

Foram acrescentados três novos casos de componente na Web e dois no Mobile. Os testes usam os componentes reais, com chamadas de API simuladas quando necessário; não substituem o fluxo E2E da T184.

### Execução

Web (em `web/ClinicalStudyPB`):

```cmd
npm test -- --maxWorkers=2
npm run lint
npm run build
```

Mobile (em `mobile/ClinicalStudyPB`):

```cmd
npm test -- --runInBand
npm run lint
npm run typecheck
```

Resultado desta etapa (Windows, 29/12/2026):

| Validação | Resultado |
|---|---|
| Web — Vitest, suíte completa | 565 aprovados de 567; dois timeouts de 5 s em testes preexistentes |
| Web — reexecução isolada de dois arquivos | 47/47 aprovados, sem falhas (29 na ficha e 18 no relatório) |
| Web — lint e build | Aprovados; aviso de tamanho de bundle no build |
| Mobile — Jest, suíte completa | 424/424 aprovados, sem falhas |
| Mobile — lint e typecheck | Aprovados; um aviso de lint em `.expo/types/router.d.ts` (arquivo gerado) |

Os dois timeouts da Web ocorreram em `FichaParticipantePage.test.tsx` (T140) e `RelatorioPage.test.tsx` (T154), fora dos testes acrescentados pela T183. Reexecução com um worker e timeout de 15 s:

```cmd
npm test -- FichaParticipantePage.test.tsx RelatorioPage.test.tsx --maxWorkers=1 --testTimeout=15000
```

Todos os 567 casos Web passaram considerando a execução inicial e a reexecução, sem somar novamente os casos repetidos. Não houve uma única execução completa Web sem falhas. Os novos casos RF23 passaram na suíte completa de cada aplicação.

## 5. Regressão completa do backend

Executada em 29/12/2026 no Windows com o mesmo código das etapas anteriores e sem alteração em classes de produção, configuração de testes, migrations ou dependências.

No contêiner PostgreSQL 16.16 e com as variáveis da seção 3 configuradas, a partir de `backend/ClinicalStudyPB`:

```cmd
mvnw.cmd -B clean verify -Djacoco.haltOnFailure=true
```

Para repetir com o H2 em memória, no mesmo CMD:

```cmd
set "SPRING_DATASOURCE_URL="
set "SPRING_DATASOURCE_USERNAME="
set "SPRING_DATASOURCE_PASSWORD="
set "SPRING_DATASOURCE_DRIVER_CLASS_NAME="
mvnw.cmd -B clean verify -Djacoco.haltOnFailure=true
```

| Banco | Executados | Aprovados | Falhas | Erros | Ignorados | Resultado |
|---|---:|---:|---:|---:|---:|---|
| PostgreSQL 16.16 | 2102 | 2102 | 0 | 0 | 0 | BUILD SUCCESS |
| H2 | 2102 | 2101 | 1 | 0 | 0 | BUILD FAILURE |
| H2 (reexecução isolada RF09) | 1 | 1 | 0 | 0 | 0 | BUILD SUCCESS |

No PostgreSQL, o JaCoCo também aprovou o limite de cobertura de linhas do domínio e dos serviços configurado no POM (80%): `All coverage checks have been met`. Assim, a regressão completa no banco-alvo e os testes específicos da T183 passaram.

### Ocorrência de regressão preexistente (RF09, T56)

O teste `AvaliacaoEndpointTest.reavaliacaoPreservaOHistorico` falhou na suíte completa H2, esperando `APROVADO` em `$[0].resultado` mas recebendo `REPROVADO`. Ambos os registros foram retornados com a mesma `dataAvaliacao` (`2026-12-29T17:05:49.2875388`); a aprovação estava vigente e a reprovação anterior não. O método `findByCandidatoIdOrderByDataAvaliacaoDesc` ordena somente pela data, sem desempate. A igualdade dos timestamps explica a ambiguidade da ordenação observada.

A reexecução isolada em H2 foi aprovada (1 teste, 0 falhas, 0 erros, 0 ignorados):

```cmd
mvnw.cmd -B -Dtest=AvaliacaoEndpointTest#reavaliacaoPreservaOHistorico test
```

Isso evidencia o caráter intermitente da falha, mas não corrige a ambiguidade nem torna retroativamente verde a suíte completa H2. O código e o teste da RF09 foram preservados, por estarem fora do escopo da T183. Recomenda-se registrar a ocorrência para avaliação em uma correção separada; o resultado do CI deve ser conferido na revisão da PR.

## 6. Cobertura JaCoCo das classes RF23

Antes da reexecução isolada da RF09, o relatório da execução completa H2 foi gerado a partir do `target/jacoco.exec` existente, pois a falha do teste interrompeu o ciclo Maven antes da geração automática do relatório:

```cmd
mvnw.cmd -B jacoco:report@relatorio
findstr /C:"GROUP,PACKAGE,CLASS" /C:"RegraConflitoDeHorario" /C:"ConflitoDeHorarioService" target\site\jacoco\jacoco.csv
```

O JaCoCo 0.8.14 analisou 123 classes e finalizou a geração com `BUILD SUCCESS`. O CSV confirmou os seguintes valores (cobertos/total):

| Classe | Instruções | Ramificações | Linhas | Métodos |
|---|---:|---:|---:|---:|
| `RegraConflitoDeHorario` | 57/57 (100%) | 10/10 (100%) | 7/7 (100%) | 5/5 (100%) |
| `RegraConflitoDeHorario.Intervalo` | 36/36 (100%) | 2/2 (100%) | 8/8 (100%) | 2/2 (100%) |
| `ConflitoDeHorarioService` | 126/126 (100%) | 2/2 (100%) | 24/24 (100%) | 5/5 (100%) |

As três classes têm zero instruções, ramificações, linhas e métodos não cobertos. A cobertura é da suíte H2 antes da reexecução isolada, não uma medição exclusiva dos testes novos. O gate aprovado no PostgreSQL foi medido separadamente pelo `verify`.

## 7. Validação posterior no CI

Em 29/12/2026, os workflows da PR #20 associados ao head `a115886bd633a5bb596686b6ad2a5ba317e41334` concluíram com sucesso. O checkout da PR testou a integração desse head com a base `develop` de então (`359a11b54c3472f09d80b79aab0d16fea20590b8`).

| Job | Resultado confirmado nos logs |
|---|---|
| Backend (Java 21 + Maven, H2) | 2102/2102, sem falhas, erros ou ignorados |
| Backend (testes no PostgreSQL 16.16) | 2102/2102, sem falhas, erros ou ignorados; 53/53 na classe de concorrência RF23 |
| Web (React + Vite) | 567/567 em 46 arquivos; lint e build aprovados |
| Mobile (Expo) | 424/424 em 31 suítes; lint e typecheck aprovados |
| Ambiente Docker (T67) | Aprovado |
| E2E Web (Smoke) | 10/10 aprovados; regressão completa da main não executada neste evento |

O JaCoCo do CI registrou **99,5% de cobertura de linhas de negócio** (2077/2087) e 99,4% do backend medido (2584/2599), com o gate mínimo de 80% aprovado.

- [CI — execução 52611839705](https://github.com/CarlosAndre172/ClinicalStudyPlatform/actions/runs/52611839705)
- [E2E Web — execução 52611839729](https://github.com/CarlosAndre172/ClinicalStudyPlatform/actions/runs/52611839729)

As ocorrências locais descritas nas seções anteriores não se repetiram neste CI. Isso não comprova que a ambiguidade da ordenação da RF09 foi corrigida; ela permanece fora do escopo. O smoke existente também não substitui o E2E específico do RF23 previsto na T184.

## 8. Aceite e passagem de bastão

- [x] RQ-T183-01 a RQ-T183-03: fronteiras e situações das visitas.
- [x] RQ-T183-04 a RQ-T183-06: conflito entre estudos, reagendamento da própria visita e atendimento de pedido.
- [x] RQ-T183-07 a RQ-T183-09: concorrência com PostgreSQL, incluindo 50 rodadas de agendamento/reagendamento sem sobreposição ou deadlock observado.
- [x] RQ-T183-10: testes de componente Web e Mobile.
- [x] Cobertura das classes de conflito registrada e gate de negócio aprovado no PostgreSQL.
- [x] CI aprovado para o commit `a115886`, incluindo as regressões anteriormente intermitentes.
- [ ] Revisão por outro integrante e integração da PR #20 após a T182; conferir o CI da versão final da PR.

A T183 acrescenta somente testes, fixtures de testes e documentação. Não modifica o contrato OpenAPI, regras de negócio, migrations, telas de produção ou dependências. As evidências são os resultados automatizados transcritos neste documento; as capturas das interfaces estão nas [evidências da T182](testes-t182.md). A T184 deverá validar o fluxo E2E com backend real e concluir as evidências e a passagem de bastão do PBI-34. A conclusão dos requisitos da T183 não implica automaticamente aprovação do PBI.
