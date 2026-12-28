# Testes da T179 · Duração no cadastro da visita prevista (RF23)

> Guia: [T179](../design/sprint5/T179-duracao-no-cadastro-da-visita-prevista.md) · Dependência: [T178](testes-t178.md)
> Branch: `feat/T179-cadastro-duracao-visitas`, base `e43d67b` (T178).
> Validação local: 28/12/2026, Windows, Java 21 e Node.js 24.11.1. Dados exclusivamente fictícios.

## 1. Resultados

| Verificação | Resultado |
|---|---|
| Backend focalizado (duração, serviço, endpoints, autorização e isolamento; H2) | 247 testes, 0 falhas, 0 erros, 0 ignorados |
| Contrato OpenAPI e Swagger, após ajuste da representação do tipo inteiro | 4 testes, 0 falhas, 0 erros |
| Componentes Web (`AbaVisitas.test.tsx` e mocks) | 39 testes, 0 falhas |
| Regressão completa do backend (H2, Maven verify) | 1974 testes, 0 falhas, 0 erros, 0 ignorados |
| Cobertura JaCoCo do código de negócio (limite configurado de 80% das linhas) | Verificações aprovadas (`All coverage checks have been met.`) |
| Regressão Web (Vitest) | 44 arquivos, 533 testes aprovados |
| Web (ESLint e build TypeScript/Vite) | Aprovados |
| E2E focalizado da Release 1 (Chromium, Web e API reais, PostgreSQL 16) | 4 testes aprovados (2 de preparação do ambiente/sessão e 2 cenários), 35,9 s |

Os números focalizados estão incluídos nas regressões e não devem ser somados. A cobertura percentual exata não foi registrada no log de execução; foi comprovado o atendimento ao limite do projeto.

## 2. Rastreabilidade

| Requisito | Comportamento validado | Evidência |
|---|---|---|
| RQ-T179-01 | POST e PUT aceitam 1, 60 e 1440; duração ausente, nula, negativa, 0, 1441, fracionária e fora do intervalo de inteiro são recusadas com 400 `DURACAO_INVALIDA` | `DuracaoDeVisitaTest`, `VisitaServiceTest`, `VisitaEndpointTest` |
| RQ-T179-02 | Duração informada é gravada; sem escrita fora de planejamento (409), nem alteração da visita após rejeição. Autorização por estudo preservada | `VisitaServiceTest`, `VisitaEndpointTest`, `AutorizacaoNosEndpointsTest`, `IsolamentoEntreEstudosTest` |
| RQ-T179-03 | Campo inteiro obrigatório (1 a 1440) no DTO e contrato; respostas e erro 400 coerentes no YAML e Swagger | `ContratoOpenApiTest`, `VisitaEndpointTest` |
| RQ-T179-04 | Campo numérico inicia em 60, aceita limites, rejeita valores inválidos sem envio; erro da API é exibido no campo e mantém os dados digitados | `AbaVisitas.test.tsx`, `mocks.test.tsx` |
| RQ-T179-05 | Duração aparece no resumo dos cartões: 60 min, 119 min, 2 h e 2 h 5 min; edição carrega a duração atual | `AbaVisitas.test.tsx`; `fluxo-completo.spec.ts` cadastra 120 min e verifica Duração: 2 h |
| RQ-T179-06 | Pesquisador fora de planejamento e coordenador consultam a duração sem formulário ou ações de edição | `AbaVisitas.test.tsx`, `VisitaEndpointTest` |
| RQ-T179-07 | Helpers de cadastro dos testes anteriores, mocks, scripts e Playwright enviam duração explícita; regressões locais aprovadas | Suítes completas do backend e da Web; Playwright focalizado |

As visitas previstas utilizam os cartões expansíveis que já existiam na aba Visitas, sem redesenho. O cadastro recebe duração de 1 a 1440 minutos; o valor padrão de 60 minutos é apenas inicial no formulário e preservado no banco pela T178. A API não aceita omissão. O término das visitas agendadas e a regra de sobreposição pertencem às tasks seguintes.

## 3. Contrato verificado

`POST /api/estudos/{estudoId}/visitas` (201) e `PUT /api/estudos/{estudoId}/visitas/{id}` (200) recebem:

```json
{
  "nome": "Retorno mensal",
  "diaPrevisto": 30,
  "tolerancia": 5,
  "duracaoMinutos": 120
}
```

A resposta `VisitaResponse` inclui `duracaoMinutos`; a listagem GET também retorna a duração persistida. Para duração inválida:

```json
{
  "status": 400,
  "codigoRegra": "DURACAO_INVALIDA",
  "mensagem": "A duração deve ser de 1 a 1440 minutos.",
  "errosCampo": [],
  "erro": "A duração deve ser de 1 a 1440 minutos.",
  "codigo": "DURACAO_INVALIDA"
}
```

O contrato original do RF06 está em [openapi-sprint2.yaml](../api/openapi-sprint2.yaml); os tipos Web e Mobile foram regenerados a partir dele com openapi-typescript 7.13.0. Durante a validação, o Swagger inicialmente publicava a duração como string; a anotação passou a indicar `implementation = Integer.class`, e o teste de consistência foi aprovado.

## 4. Reprodução

Backend, a partir de `backend/ClinicalStudyPB` com o perfil de testes padrão (H2):

```cmd
mvnw.cmd -B verify "-Djacoco.haltOnFailure=true"
```

Web, a partir de `web/ClinicalStudyPB`:

```cmd
npm ci --include=dev
npm test
npm run lint
npm run build
```

E2E: PostgreSQL de demonstração iniciado por `docker compose up -d --wait db` na raiz, backend executado com o JAR gerado pelo Maven e perfil `demo`, Web servida pelo Vite preview. Configure `.env.e2e` a partir de `.env.e2e.example` e execute em `web/ClinicalStudyPB`:

```cmd
npx playwright install chromium
npm run test:e2e -- e2e/tests/fluxo-completo.spec.ts --project=chromium
```

O cenário verifica o cadastro e a exibição de uma visita com 120 minutos, continua o fluxo de recrutamento, consentimento e inclusão e utiliza a API real. As capturas/relatórios do Playwright são gerados no diretório local de resultados.

## 5. Limitações e acompanhamento

- Foi executado o E2E focalizado com PostgreSQL real. A suíte completa de testes Java em PostgreSQL é executada no workflow CI das PRs. Já o workflow E2E Web executa apenas os testes smoke nas PRs (para `develop` e `main`) e a regressão completa nos pushes para `main`. A suíte Java em PostgreSQL e a regressão E2E completa não foram executadas localmente.
- Na PR #16, os workflows CI (incluindo PostgreSQL e Mobile) e E2E Web (Smoke) foram aprovados para o commit `1faba70`. Novas alterações exigem nova conferência do CI; a aprovação do smoke não comprova a execução da regressão E2E completa.
- Nenhuma tela Mobile foi alterada (apenas o tipo compartilhado regenerado). A checagem de tipos, o lint e os testes Mobile foram validados no CI, não localmente.
- Durante a instalação Web, o npm informou incompatibilidade de versão de Node.js de algumas dependências e vulnerabilidades no conjunto de dependências existente. Os testes e o build passaram. Não houve alteração de versões ou do lockfile nesta task; a avaliação dessas dependências deve ocorrer separadamente.
- A aprovação e integração do Pull Request dependem da revisão da equipe. A T180 tratará a sobreposição de horários, e a T181/T182 ampliarão os contratos e telas de agenda.
