# Testes da T181 · Término e conflito nos endpoints e no Swagger (RF23)

> Guia: [T181](../design/sprint5/T181-termino-e-conflito-nos-endpoints-e-no-swagger.md) · Dependência: [T180](../design/sprint5/T180-regra-de-conflito-de-horarios.md)
> Branch: `feat/T181-termino-conflito-endpoints`, base `3ad54e78624e1fcf8fa9dce4a3e373b475f23d54` (T180).
> Validação local: 28/12/2026, Windows, Java 21. Dados exclusivamente fictícios.

## 1. Resultados

| Verificação | Resultado |
|---|---|
| Backend focalizado (`AgendamentoConflitoEndpointTest`, H2) | 3 testes, 0 falhas, 0 erros, 0 ignorados |
| Contratos OpenAPI (Sprints 2 a 5) e Swagger (`SwaggerSprint4Test`) | 220 testes, 0 falhas, 0 erros |
| Regressão completa do backend (H2, Maven verify) | 2032 testes, 0 falhas, 0 erros, 0 ignorados |
| Cobertura JaCoCo do código de negócio (limite de 80% das linhas) | Aprovada (`All coverage checks have been met.`) |
| Regressão Web (Vitest) | 44 arquivos, 533 testes aprovados |
| Web (ESLint e build TypeScript/Vite) | Aprovados |
| Regressão Mobile (Jest) | 30 suítes, 404 testes aprovados |
| Mobile (ESLint e TypeScript typecheck) | Aprovados |
| Conferência do Swagger UI (backend real, PostgreSQL de demonstração e Chromium automatizado) | 3 capturas geradas; campos de agenda, resposta 409 e descrição do 400 verificados |

Total das regressões automatizadas: **2969 testes aprovados** (backend, Web e Mobile). Os números focalizados e de contrato estão incluídos na regressão do backend e não são somados novamente. O log comprova o atendimento à meta de cobertura; o percentual exato não foi registrado.

## 2. Rastreabilidade

| Requisito | Comportamento validado | Evidência |
|---|---|---|
| RQ-T181-01 | Duração e término em agenda, detalhe da visita, histórico e visitas do participante. Duração registrada no agendamento; sem agendamento, duração prevista e término nulo. Virada do dia e conversão no fuso do centro | `VisitaHorarioDtoTest`, `AgendamentoEndpointTest`, testes de agenda, histórico e minhas visitas |
| RQ-T181-02 | Formatos de `MinhaSolicitacaoResponse` e `SolicitacaoResponse` preservados; horários atuais continuam em `dataHoraVisita` e `dataHoraAtual` | `ContratoOpenApiSprint4Test`, `SolicitacaoEndpointTest`, `SolicitacaoMeEndpointTest` |
| RQ-T181-03 | `ErroResponse.detalhes` é um objeto livre opcional; o handler preserva o formato anterior e omite detalhes quando vazios. Sem leitura do estudo conflitante, não revela seus dados | `ConflitoRegraExceptionTest`, `ConflitoDeHorarioServiceTest`, `SwaggerSprint4Test` |
| RQ-T181-04 | POST de agendamento, PUT de reagendamento e POST de atendimento devolvem 409 com código, mensagem e cinco campos de detalhes quando autorizados. Rejeição mantém horário original e pedido pendente | `AgendamentoConflitoEndpointTest`, `SwaggerSprint4Test`, `ContratoOpenApiSprint3Test`, `ContratoOpenApiSprint4Test` |
| RQ-T181-05 | Campos novos, exemplos de conflito e descrição de `DURACAO_INVALIDA` coerentes entre YAML e documentação gerada | Testes de contrato e Swagger, capturas da seção 3 |
| RQ-T181-06 | Oito arquivos de tipos regenerados por `npm run api:tipos` (Sprints 2 a 5 para Web e Mobile); fixtures e mocks ajustados ao contrato | Commit `380d45a`, builds e testes dos dois clientes |

## 3. Contrato e evidências do Swagger

Os contratos estão em [openapi-sprint2.yaml](../api/openapi-sprint2.yaml), [openapi-sprint3.yaml](../api/openapi-sprint3.yaml), [openapi-sprint4.yaml](../api/openapi-sprint4.yaml) e [openapi-sprint5.yaml](../api/openapi-sprint5.yaml).

### Duração e término

O schema `AgendaItemResponse` contém `duracaoMinutos` (inteiro obrigatório, de 1 a 1440) e `dataHoraTermino` (date-time obrigatório). Os campos também estão nos demais modelos de visita previstos na T181.

![Schema de agenda com duração e término](../imagens/sprint5/t181-swagger-agenda.png)

### Erro 409 CONFLITO_DE_HORARIO

O exemplo de agendamento mostra o formato único de erro, com os detalhes `visitaAgendadaId`, `visitaNome`, `estudoTitulo`, `dataHora` e `dataHoraTermino`. Quando o autor não tem leitura do estudo conflitante, a mensagem é genérica e o objeto não é enviado. A documentação e os testes verificam o mesmo código nas operações de reagendamento e atendimento.

![Exemplo documentado do erro 409](../imagens/sprint5/t181-swagger-conflito-409.png)

### Erro 400 DURACAO_INVALIDA

A descrição do 400 no cadastro da visita planejada continua documentando `DURACAO_INVALIDA`, preservando o contrato da T179.

![Resposta 400 no cadastro de visita planejada](../imagens/sprint5/t181-swagger-duracao-400.png)

As capturas são da documentação publicada pelo backend, não de requisições executadas pela interface do Swagger. Os testes de integração verificam o comportamento efetivo dos endpoints.

## 4. Reprodução

Backend (a partir de `backend/ClinicalStudyPB`, com o perfil H2 dos testes):

```cmd
mvnw.cmd -B test "-Dtest=AgendamentoConflitoEndpointTest"
mvnw.cmd -B verify "-Djacoco.haltOnFailure=true"
```

Web (a partir de `web/ClinicalStudyPB`):

```cmd
npm run api:tipos
npm run build
npm test
npm run lint
```

Mobile (a partir de `mobile/ClinicalStudyPB`):

```cmd
npm run api:tipos
npm run typecheck
npm test -- --runInBand
npm run lint
```

Para refazer as três capturas, inicie o backend atualizado na porta 8081 com o banco de demonstração, instale o Chromium do Playwright se necessário e execute a partir de `web/ClinicalStudyPB`:

```cmd
npx playwright install chromium
node scripts/capturar-swagger-t181.cjs
```

O script compara os elementos relevantes de `/v3/api-docs`, navega na documentação e grava as imagens em `docs/imagens/sprint5/`, sem autenticar ou executar operações de escrita.

## 5. Limitações e acompanhamento

- A suíte completa do backend foi executada localmente com H2. A instância PostgreSQL de demonstração foi utilizada para publicar e capturar o Swagger; isso não equivale à execução da regressão Java em PostgreSQL, que deve ser conferida no CI.
- As telas da Web e do Mobile não foram alteradas. A apresentação de duração, término e conflito nas interfaces permanece na T182; testes adicionais de fronteira e concorrência e E2E do PBI permanecem nas T183 e T184.
- Na instalação das dependências Mobile, o npm reportou 37 vulnerabilidades (27 moderadas, 9 altas e 1 crítica). Não houve alteração de dependências nem do lockfile na T181; a avaliação desses avisos deve ser tratada separadamente.
- Revisão da equipe, CI da PR e integração ainda precisam ser confirmados no GitHub.
