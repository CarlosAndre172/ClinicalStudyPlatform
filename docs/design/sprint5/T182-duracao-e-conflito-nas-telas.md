# T182 · Duração e conflito nas telas

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 3h · **Prazo:** Qua 30/12  
> **Depende de:** T181  
> **Situação:** Implementada e validada localmente (testes e capturas com mocks); revisão da PR e integração pendentes.

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Mostrar o horário de início e término na agenda e no agendamento, tratar o 409 no diálogo indicando com qual visita há conflito e mantendo o que foi digitado, e mostrar o término no detalhe da visita no app.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Web: `AbaAgenda`, `AgendamentoParticipantePage` (RF12), `FormularioDataHora` (data e hora com a janela da visita), `LinhaDoTempoVisitas`, `VisitaAgendadaPage`; mensagens por código em `mensagensAcompanhamento.ts` e `interpretarErroDeAgendamento`.
- App: `app/visitas/[visitaId].tsx` e `utils/` de formatação de data.
- O 409 `CONFLITO_DE_HORARIO` e `dataHoraTermino` vêm da T181.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAgenda.tsx` | Alterar | Coluna "Horário" com início e término |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AgendamentoParticipantePage.tsx` | Alterar | Mostra término; trata o 409 |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/FormularioDataHora.tsx` | Alterar | Mantém os dados no erro; mostra o término previsto |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/mensagensAcompanhamento.ts` | Alterar | `CONFLITO_DE_HORARIO` com `detalhes` |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/LinhaDoTempoVisitas.tsx` | Alterar | Término |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/VisitaAgendadaPage.tsx` | Alterar | Término |
| `web/ClinicalStudyPB/src/utils/formatarHorario.ts` | Criar | `formatarIntervalo(inicio, termino)` |
| `mobile/ClinicalStudyPB/src/app/visitas/[visitaId].tsx` | Alterar | Término no detalhe |
| `mobile/ClinicalStudyPB/src/utils/formatarHorario.ts` | Criar | Mesmo formato |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T182-NN`) precisam estar atendidos para a task ser concluída.

### Web
- **RQ-T182-01** A agenda e as telas de agendamento mostram "início – término" (por exemplo `09:00 – 10:00`; quando o término cai em outro dia, com a data) e a duração ("1 h").
- **RQ-T182-02** No diálogo de agendar e reagendar, o término previsto aparece enquanto o usuário escolhe a data e a hora (duração da visita prevista).
- **RQ-T182-03** O 409 `CONFLITO_DE_HORARIO` mostra, **no próprio diálogo**, "Conflito com «Retorno A» do estudo «X» (09:00 – 10:00)", lendo `detalhes`; o diálogo continua aberto e **mantém a data e a hora digitadas**.
- **RQ-T182-04** Os demais erros de agendamento seguem como estão; o foco volta ao campo de data e hora.

### App
- **RQ-T182-05** O detalhe da visita mostra o horário de início e término e a duração; a lista de próximas visitas, o início e o término em uma linha.

### Acessibilidade
- **RQ-T182-06** A mensagem de conflito usa `role="alert"` e está ligada ao campo (`aria-describedby`).

## 5. Contrato, regras e códigos de erro

Seção 4.2 das convenções (`duracaoMinutos`, `dataHoraTermino`) e `CONFLITO_DE_HORARIO` com `detalhes`.

## 6. Testes

Web: formatação do intervalo (mesmo dia, virada de dia), diálogo com 409 mantendo os valores, mensagem por código, somente leitura do pesquisador. App: detalhe com término. Os testes completos são da T183. Resultados e evidências visuais: [testes da T182](../../testes/testes-t182.md).

## 7. Critérios de aceite

- [x] Início e término aparecem na agenda, no agendamento e no app.
- [x] O 409 indica a visita em conflito e não apaga o que foi digitado.

> Critérios confirmados por testes automatizados e capturas das interfaces com dados fictícios (ver evidências). O E2E com backend real permanece na T184.

## 8. Cuidados e fora de escopo

- Formatar no fuso da aplicação (o mesmo que a API devolve), nunca no do navegador.
- Não repetir a regra de conflito no cliente: a API decide.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF23** (interface Web; requisitos relacionados: RF06, RF12, RF19): “Registrar a duração das visitas e impedir agendamentos ou reagendamentos com sobreposição de horários para o mesmo participante.”

### 9.2 Critério de aceite do PBI (planejamento)

> a duração é maior que zero; o conflito considera início e término; visitas canceladas não bloqueiam; uma visita pode começar quando outra termina; a API impede agendar ou reagendar com conflito.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T182 · Duração e conflito nas telas.** Primeiro mostre o horário de início e término na agenda e no agendamento. Depois trate o 409 no diálogo, indicando com qual visita há conflito e mantendo os dados digitados. Por fim, mostre o término também no detalhe da visita no app.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
