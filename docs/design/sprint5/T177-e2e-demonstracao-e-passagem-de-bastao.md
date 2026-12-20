# T177 · E2E, demonstração e passagem de bastão

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 3h · **Prazo:** Qua 23/12  
> **Depende de:** T175, T176  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar a demonstração com a conta de dois papéis, o cenário Playwright e o passo do Maestro que a usam, salvar as capturas, atualizar o README e passar o bastão a I3 com a nota de como verificar permissão por estudo em um endpoint novo.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `ApiE2E` e as fixtures em `web/ClinicalStudyPB/e2e/` montam a partida pela API (o CI não carrega o perfil `demo`); `capturar` grava em `test-results/capturas/`.
- `.maestro/fluxo-visitas.yaml`, `fluxo-solicitacoes.yaml` e `e2e-release2.yaml` são o modelo dos fluxos do app.
- `DemoDataIntegrationTest` conta linhas no banco inteiro e quebra com estudos novos (seção 8 das convenções).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_33_papeis_por_estudo.sql` | Criar | Estudos A e B, conta `demo.doispapeis@clinicalstudy.test` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoDataIntegrationTest.java` | Alterar | Contagens filtradas pelos estudos das Sprints 3 e 4 |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoPapeisPorEstudoTest.java` | Criar | Confere os dados e o isolamento da demonstração |
| `web/ClinicalStudyPB/e2e/tests/papeis-por-estudo.spec.ts` | Criar | Cenário da conta de dois papéis |
| `web/ClinicalStudyPB/e2e/pages/PapeisPage.ts` | Criar | Page object |
| `web/ClinicalStudyPB/e2e/support/api.ts` | Alterar | `contaComDoisPapeis`, `vincularPesquisador` |
| `mobile/ClinicalStudyPB/.maestro/fluxo-papeis.yaml` | Criar | Login da conta de dois papéis no app |
| `docs/imagens/sprint5/` | Criar | `rf31-estudo-a`, `rf31-sem-acesso-b`, `rf31-app-estudo-b`, `rf31-vinculos` |
| `README.md` | Alterar | RF31 na web e no app |
| `docs/sprint5/bastao-pbi-33.md` | Criar | Nota para I3 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T177-NN`) precisam estar atendidos para a task ser concluída.

### Demonstração
- **RQ-T177-01** `R__demo_33_papeis_por_estudo.sql` (repetível, `INSERT ... WHERE NOT EXISTS`, ids `d8500000-...33NN`): estudos "Demo - Papéis por estudo A" e "B" (seção 8 das convenções), a conta `demo.doispapeis@clinicalstudy.test` (PESQUISADOR no A, PARTICIPANTE no B com `CAND-001` e duas visitas futuras) e o responsável do B (`demo.pesquisador@`).
- **RQ-T177-02** Rodar duas vezes não duplica. Ajustar `DemoDataIntegrationTest` e criar `DemoPapeisPorEstudoTest`.

### E2E
- **RQ-T177-03** Playwright: montar o par de estudos e a conta **pela API** (administrador cria a conta e o vínculo; coordenador vincula a participação); entrar com a conta, abrir o Estudo A e ver as abas do pesquisador; tentar abrir o Estudo B pela URL e ver "Sem acesso"; conferir pela API que o 404 vale.
- **RQ-T177-04** Maestro `fluxo-papeis.yaml`: entrar no app com a **mesma** credencial e ver o Estudo B (e só ele); capturar a tela.

### Entrega
- **RQ-T177-05** Salvar as capturas em `docs/imagens/sprint5/`; atualizar o README com RF31 (regras, erros, capturas) e marcar RF31 concluído.
- **RQ-T177-06** Provar a estabilidade do E2E com `--repeat-each=3`.
- **RQ-T177-07** Nota `docs/sprint5/bastao-pbi-33.md` para I3: onde está a matriz, a conta de dois papéis e **como verificar permissão por estudo em um endpoint novo** (chamar `exigir`, escolher a `Operacao`, escrever o teste de isolamento no modelo da T176).

## 5. Contrato, regras e códigos de erro

Seção 8 das convenções (dados) e `matriz-de-permissoes.md`.

## 6. Testes

`npm run test:e2e -- papeis-por-estudo`; `./mvnw -Dtest=DemoPapeisPorEstudoTest,DemoDataIntegrationTest test`; fluxo Maestro local no emulador.

## 7. Critérios de aceite

- [ ] E2E verde localmente e no CI; fluxo Maestro executado e capturado.
- [ ] RF31 documentado e bastão entregue a I3.

## 8. Cuidados e fora de escopo

- A suíte E2E web não tem sessão de participante: a parte do participante é o Maestro e a API.
- Rolar ao topo antes das capturas (ver `AgendaPage.rolarParaOTopo`).

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF31** (interface Web/Mobile; requisitos relacionados: RF01, RF02, RF03, RF17): “Permitir que uma mesma conta atue como pesquisador em um estudo e participante em outro, com permissões específicas para cada vínculo.”

### 9.2 Critério de aceite do PBI (planejamento)

> a mesma conta é pesquisadora no Estudo A e participante no Estudo B; o papel em um estudo não dá permissão em outro; como participante, a pessoa vê só os próprios dados; as restrições valem na API; a mesma credencial entra na web e no app; contas e vínculos existentes são preservados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 1 | RF31: o papel passa a ser por estudo (vínculo conta + estudo + papel: PESQUISADOR ou PARTICIPANTE). ADMINISTRADOR e COORDENADOR continuam perfis globais da conta. Uma conta não tem os dois papéis no mesmo estudo. O administrador cria o vínculo de pesquisador; o coordenador continua vinculando a conta ao participante | T171 a T177 |

### 9.4 Texto original da task no planejamento

> **T177 · E2E, demonstração e passagem de bastão.** Primeiro crie o script de demonstração (perfil demo, repetível) com uma conta pesquisadora em um estudo e participante em outro. Depois escreva o cenário Playwright que entra com essa conta e confere o que aparece em cada estudo, e o passo equivalente no Maestro. Em seguida salve as capturas e atualize o README. Por fim, passe o bastão a I3 com uma nota curta: como verificar permissão por estudo em um endpoint novo.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
