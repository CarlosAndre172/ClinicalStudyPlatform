# T184 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-34 · RF23 Duração das visitas e conflito de horários  
> **Responsável:** I3 · **Estimativa:** 2h · **Prazo:** Qui 31/12  
> **Depende de:** T182, T183  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o E2E que tenta agendar em cima de outra visita e depois agenda no horário livre, atualizar os dados de demonstração com durações, salvar as capturas, atualizar o README e passar o bastão a I7.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `ApiE2E` monta estudo, participante e visitas pela API; `AgendaPage` e `AgendamentoParticipantePage` (e2e) são os page objects do agendamento.
- `R__demo_*` das Sprints 3 e 4 continuam válidos (a duração tem `DEFAULT 60`); o novo script só **acrescenta** o estudo da demonstração do conflito.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/duracao-conflito.spec.ts` | Criar | Conflito e horário livre |
| `web/ClinicalStudyPB/e2e/pages/AgendamentoParticipantePage.ts` | Alterar | Mensagem de conflito |
| `web/ClinicalStudyPB/e2e/support/api.ts` | Alterar | `criarVisita` com duração; `agendar` |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_34_duracao_conflito.sql` | Criar | Estudo "Demo - Duração e conflito" |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoDuracaoConflitoTest.java` | Criar | Confere a demonstração |
| `docs/imagens/sprint5/` | Alterar | `rf23-duracao`, `rf23-conflito`, `rf23-horario-livre` |
| `README.md` | Alterar | RF23 |
| `docs/sprint5/bastao-pbi-34.md` | Criar | Nota para I7 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T184-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T184-01** Cenário Playwright montado pela API: estudo em recrutamento com duas visitas previstas (30 e 60 minutos), participante incluído e uma visita agendada às 10:00 (60 min).
- **RQ-T184-02** O coordenador tenta agendar a segunda às 10:30: o diálogo mostra o conflito com a visita e **mantém** os dados; depois agenda às 11:00 (exatamente no término) e o agendamento é aceito.
- **RQ-T184-03** Conferir pela API a duração e o término das duas visitas; dados únicos por execução e `--repeat-each=3` verde.

### Demonstração
- **RQ-T184-04** `R__demo_34_duracao_conflito.sql` (seção 8 das convenções): visitas de 30 e 60 minutos, uma visita às 10:00-11:00 e um horário livre às 11:00, uma visita **cancelada** que não bloqueia e a conta de dois papéis com visita no outro estudo às 10:30 (conflito entre estudos).
- **RQ-T184-05** Repetível e conferido por `DemoDuracaoConflitoTest`; atualizar o `DemoDataIntegrationTest` se a contagem mudar.

### Entrega
- **RQ-T184-06** Capturas copiadas para `docs/imagens/sprint5/` e README com o RF23 (regras, erro e capturas); RF23 marcado como concluído.
- **RQ-T184-07** Nota `docs/sprint5/bastao-pbi-34.md` para **I7**: a regra de conflito está pronta para a aprovação do RF24 (`ConflitoDeHorarioService`, a ordem de bloqueio conta → participação → visita → solicitação e o `detalhes` do 409).

## 5. Contrato, regras e códigos de erro

Seção 8 das convenções (dados) e `CONFLITO_DE_HORARIO`.

## 6. Testes

`npm run test:e2e -- duracao-conflito` (com `--repeat-each=3`); `./mvnw -Dtest=DemoDuracaoConflitoTest test`.

## 7. Critérios de aceite

- [ ] E2E verde localmente e no CI; demonstração repetível.
- [ ] RF23 documentado e bastão entregue a I7.

## 8. Cuidados e fora de escopo

- Rolar ao topo antes das capturas.
- Os horários do E2E são relativos a hoje e dentro da janela da visita, para o RF12 não recusar antes do conflito.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF23** (interface Web; requisitos relacionados: RF06, RF12, RF19): “Registrar a duração das visitas e impedir agendamentos ou reagendamentos com sobreposição de horários para o mesmo participante.”

### 9.2 Critério de aceite do PBI (planejamento)

> a duração é maior que zero; o conflito considera início e término; visitas canceladas não bloqueiam; uma visita pode começar quando outra termina; a API impede agendar ou reagendar com conflito.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T184 · E2E, demonstração e passagem de bastão.** Primeiro escreva o cenário Playwright que tenta agendar em cima de outra visita e depois agenda no horário livre. Depois atualize os dados de demonstração com durações. Por fim, salve as capturas, atualize o README e passe o bastão a I7: regra de conflito pronta para a aprovação do RF24.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
