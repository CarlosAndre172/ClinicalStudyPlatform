# Testes da T182 · Duração e conflito nas telas (RF23)

> Guia: [T182](../design/sprint5/T182-duracao-e-conflito-nas-telas.md) · Dependência: [T181](../design/sprint5/T181-termino-e-conflito-nos-endpoints-e-no-swagger.md)
> Branch: `feat/T182-duracao-conflito-telas`, base `359a11b54c3472f09d80b79aab0d16fea20590b8` (develop com T181).
> Validação automatizada e visual local: 29/12/2026, Windows. Dados de testes exclusivamente fictícios.

## 1. Resultados

| Verificação | Resultado |
|---|---|
| Regressão Web (Vitest, após etapa 2) | 45 arquivos, 564 testes aprovados |
| Web (ESLint e build TypeScript/Vite) | Aprovados |
| Regressão Mobile (Jest, após etapa 3) | 31 suítes, 420 testes aprovados |
| Regressão Mobile após ajuste de revisão (Jest, Linux) | 31 suítes, 422 testes aprovados |
| Mobile (ESLint e TypeScript typecheck, inclusive após o ajuste) | Aprovados |
| `git diff --check` após a etapa 3 | Sem erros |
| Conferência visual Web e Mobile | 5 capturas geradas e conferidas (3 Web e 2 Expo Web), com dados fictícios |

**986 testes aprovados** nas regressões Web (564) e Mobile (422), sem somar novamente os testes executados em etapas anteriores. Nenhuma suíte do backend foi executada novamente localmente neste ajuste, pois o contrato e a regra de negócio da T181 não foram alterados.

Na primeira etapa, um teste preexistente do painel (T146) excedeu o tempo limite na máquina Windows. A execução isolada de `PainelEstudo.test.tsx` aprovou seus 11 testes, e a regressão Web após a etapa 2 foi aprovada integralmente.

Durante a revisão, dois testes de regressão reproduziram a inconsistência entre o horário da API (UTC−04:00) e o fuso do dispositivo (America/Sao_Paulo, UTC−03:00 nas datas das fixtures). Os novos casos falharam antes do ajuste e passaram depois; as duas suítes focadas aprovaram 39 testes. A navegação do detalhe para o reagendamento mantém o intervalo inclusive na virada do dia, e o cartão da solicitação mantém o horário inicial da visita sem alterar a data de criação do pedido.

## 2. Rastreabilidade

| Requisito | Comportamento validado por testes | Evidência automatizada |
|---|---|---|
| RQ-T182-01 | Agenda, agendamento, linha do tempo e detalhe exibem início, término e duração. A virada de dia mostra ambas as datas e a formatação mantém o horário da API | `formatarHorario.test.ts`, `AbaAgenda.test.tsx`, `AgendamentoParticipantePage.test.tsx`, `LinhaDoTempoVisitas.test.tsx`, `VisitaAgendadaPage.test.tsx` |
| RQ-T182-02 | Prévia atualizada ao digitar data/hora; no reagendamento, usa a duração gravada da visita. A prévia também calcula o término no dia seguinte | `formatarHorario.test.ts`, `AgendamentoParticipantePage.test.tsx`, `AbaAgenda.test.tsx` |
| RQ-T182-03 | 409 `CONFLITO_DE_HORARIO` mantém o formulário aberto e os valores; permite corrigir e reenviar. Exibe detalhes autorizados, ou mensagem genérica quando ausentes/incompletos | `erros.test.ts`, `mensagensAcompanhamento.test.ts`, `AgendamentoParticipantePage.test.tsx`, `AbaAgenda.test.tsx`, `DialogoAtender.test.tsx` |
| RQ-T182-04 | Mantém mensagens por código, tratamento de janela e data, foco no campo com erro e leitura sem ações de escrita para pesquisador | `mensagensAcompanhamento.test.ts`, `AgendamentoParticipantePage.test.tsx`, `AbaAgenda.test.tsx`, `VisitaAgendadaPage.test.tsx`, `DialogoAtender.test.tsx` |
| RQ-T182-05 | App apresenta início e término no cartão e detalhe, duração no detalhe, intervalo que vira o dia, horário consistente no reagendamento e no cartão da solicitação, e dados atualizados ao retornar ao foco | `utils/__tests__/formatarHorario.test.ts`, `app/__tests__/visitas.test.tsx`, `components/__tests__/visitas-componentes.test.tsx`, `telas/__tests__/detalhe-visita-acoes.test.tsx`, `telas/__tests__/reagendar.test.tsx`, `components/__tests__/solicitacoes-componentes.test.tsx` (Mobile) |
| RQ-T182-06 | Alerta de conflito anunciado com `role="alert"`, associado a data e hora por `aria-describedby`, com foco na hora e indicação de campo inválido | `AgendamentoParticipantePage.test.tsx`, `AbaAgenda.test.tsx`, `DialogoAtender.test.tsx` |

### Decisões de implementação

- O término efetivo é lido de `dataHoraTermino`; apenas a prévia do formulário calcula o término local a partir da duração. Não se repete a regra de sobreposição no cliente.
- A formatação do intervalo preserva o fuso do horário recebido da API, inclusive ao cruzar a meia-noite. No Mobile, o reagendamento reutiliza o início e o término efetivos; o cartão da solicitação mostra apenas o início, pois seu DTO não fornece o término. As demais datas do pedido (como a criação) mantêm a formatação anterior.
- O tratamento do 409 também foi aplicado ao diálogo de atendimento da solicitação de reagendamento. Não foi adicionada uma prévia baseada em duração nesse diálogo, pois o DTO atual não fornece esse campo; o fluxo prévio dedicado a conflitos é objeto da T188.
- A exibição de duração em horas nas telas de acompanhamento não altera o formato já adotado no cadastro da visita prevista (T179).
- Sem detalhes autorizados, a interface não tenta buscar ou deduzir o estudo ou a visita em conflito.

## 3. Reprodução dos testes

Web (a partir de `web/ClinicalStudyPB`):

```cmd
npm test -- --maxWorkers=2
npm run lint
npm run build
```

Mobile (a partir de `mobile/ClinicalStudyPB`):

```cmd
npm test -- --runInBand
npm run lint
npm run typecheck
```

## 4. Evidências visuais e reprodução

O script `web/ClinicalStudyPB/scripts/capturar-telas-t182.mjs` foi preparado para abrir as aplicações reais em Chromium, usando respostas simuladas da API na Web e os mocks do próprio app em Expo Web. Não realiza gravações no backend. A execução no Windows em 29/12/2026 concluiu as cinco capturas; as imagens Web foram regeneradas após ajuste da rolagem do cabeçalho fixo. O script verifica os horários, a prévia, o 409, a preservação dos campos, o foco na hora e a associação do alerta aos campos. As capturas foram conferidas visualmente.

Para executar em Windows, abra um CMD na raiz do repositório para cada aplicação:

**CMD 1 — Web:**

```cmd
cd web\ClinicalStudyPB
npm run dev -- --host 127.0.0.1 --port 5173
```

**CMD 2 — Mobile (Expo Web):**

```cmd
cd mobile\ClinicalStudyPB
set "EXPO_PUBLIC_USE_MOCKS=true"
npm run web
```

**CMD 3 — Captura:**

```cmd
cd web\ClinicalStudyPB
npx playwright install chromium
node scripts/capturar-telas-t182.mjs
```

Para capturar somente a Web, execute antes do script:

```cmd
set "SOMENTE_WEB=true"
```

Arquivos gerados em `docs/imagens/sprint5/`:

| Arquivo | Conferir |
|---|---|
| `t182-web-agenda.png` | Horários inicial e final, duração de 1 h e 45 min e virada de dia |
| `t182-web-termino-previsto.png` | Data e hora preenchidas e término previsto atualizado |
| `t182-web-conflito.png` | Conflito com nome de visita e estudo, horário conflitante e dados preservados |
| `t182-mobile-proximas.png` | Intervalo no cartão de próxima visita |
| `t182-mobile-detalhe.png` | Intervalo e duração no detalhe |

### 4.1 Agenda Web

A agenda apresenta 29/12/2026, das 09:30 às 10:30 (1 h), e uma visita que começa às 23:30 e termina às 00:15 do dia seguinte (45 min). Ambos os dias aparecem no segundo intervalo.

![Agenda com duração e término no mesmo dia e no dia seguinte](../imagens/sprint5/t182-web-agenda.png)

### 4.2 Prévia de término no agendamento

Para uma visita de 1 h em 25/01/2027 às 09:30, a interface mostra o término previsto às 10:30 antes do envio.

![Prévia de término de visita de uma hora](../imagens/sprint5/t182-web-termino-previsto.png)

### 4.3 Tratamento do conflito HTTP 409

A resposta simulada identifica Retorno A, do estudo de demonstração B, em 25/01/2027 das 09:00 às 10:00. O formulário permanece aberto, com 25/01/2027 e 09:30 preservados, término previsto às 10:30 e foco no campo de hora. O alerta orienta o coordenador a escolher outro horário.

![Alerta de conflito com visita, estudo, intervalo e campos preservados](../imagens/sprint5/t182-web-conflito.png)

### 4.4 Próximas visitas e detalhe no Mobile

O cartão Retorno 30 dias mostra o intervalo de 29/11/2026, das 09:30 às 10:30. Ao abrir o detalhe, o mesmo intervalo aparece acompanhado da duração de 1 h.

![Lista de próximas visitas em Expo Web](../imagens/sprint5/t182-mobile-proximas.png)

![Detalhe de visita em Expo Web com término e duração](../imagens/sprint5/t182-mobile-detalhe.png)

Os dados fixos dos mocks Mobile são fictícios; as datas das visitas são as datas das fixtures e não dependem do relógio do teste. Expo Web não é execução nativa em Android e as respostas simuladas não substituem a API real. Na captura da lista em Expo Web, a extremidade inferior das legendas da navegação está parcialmente cortada pelo viewport; os horários, cartões e títulos da task permanecem legíveis.

Na Web, o script registrou avisos de rota não simulada para `GET /api/paineis/estudos` durante a passagem pela página inicial. As rotas utilizadas nas capturas seguintes funcionaram e as verificações do script concluíram.

## 5. Limitações e passagem de bastão

- Implementação, testes de componente, capturas e conferência visual concluídos com mocks. O ajuste identificado na revisão foi validado por testes automatizados; a CI e a nova conferência da PR precisam validar o commit com esse ajuste. As cinco capturas anteriores permanecem válidas; não foram produzidas novas capturas para o ajuste. A integração real e a execução nativa permanecem pendentes.
- Backend, OpenAPI, banco e dependências não foram modificados nesta task. Consulte as [evidências da T181](testes-t181.md) para a validação dos contratos.
- T183 amplia cobertura de fronteiras, isolamento e concorrência; T184 entrega o E2E com backend real, dados de demonstração do RF23 e passagem de bastão do PBI. Não se declara concluído o PBI-34 apenas com a T182.
