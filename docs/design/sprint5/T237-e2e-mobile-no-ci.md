# T237 · E2E Mobile no CI

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 3h · **Prazo:** Qui 11/02  
> **Depende de:** T234  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Ampliar o fluxo Maestro com a conta de dois papéis, a decisão de reagendamento e a retirada imediata, rodar no emulador do CI e guardar as capturas geradas no repositório.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `.maestro/e2e-release2.yaml` e os fluxos `fluxo-*.yaml` (Sprint 4); `.github/workflows/e2e-mobile.yml` roda Maestro em emulador Android com o backend `demo`.
- O app **recusa** conta que não seja do perfil PARTICIPANTE; a conta com dois papéis (`demo.doispapeis`) é PESQUISADOR com vínculo PARTICIPANTE (T175, ajustes 4 e 6): no app entra como participante do estudo dela.
- Fluxos novos: `fluxo-retirada-imediata.yaml` (T198) e o de decisão (T191).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `mobile/ClinicalStudyPB/.maestro/e2e-release3.yaml` | Criar | Fluxo completo da Release 3 |
| `mobile/ClinicalStudyPB/.maestro/fluxo-dois-papeis.yaml` | Criar | Entrada com a conta de dois papéis |
| `mobile/ClinicalStudyPB/.maestro/fluxo-decisao-reagendamento.yaml` | Criar | Pedido e resposta decidida pelo pesquisador |
| `mobile/ClinicalStudyPB/.maestro/fluxo-retirada-imediata.yaml` | Alterar | Integra ao fluxo completo |
| `mobile/ClinicalStudyPB/.maestro/subfluxos/` | Alterar | Passos compartilhados |
| `.github/workflows/e2e-mobile.yml` | Alterar | Roda `e2e-release3.yaml` e publica as capturas |
| `docs/imagens/mobile-release3/` | Criar | Capturas de cada passo |
| `docs/sprint5/e2e-mobile-release3.md` | Criar | Evidência: comando, resultado, link do run |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T237-NN`) precisam estar atendidos para a task ser concluída.

### Fluxos
- **RQ-T237-01** **Dois papéis:** entra com `demo.doispapeis`, vê só os estudos em que é participante e **não** vê nem pode abrir os estudos em que é pesquisador; sai.
- **RQ-T237-02** **Decisão de reagendamento:** o participante pede o reagendamento; o pedido é decidido (via API de apoio, pelo pesquisador do estudo) e o app mostra a resposta, o horário vigente e o selo; segundo caso: recusa com justificativa.
- **RQ-T237-03** **Retirada imediata:** o participante abre "Retirar-me", marca a ciência, confirma nos dois passos e vê o estudo **Retirado**; as visitas futuras somem.
- **RQ-T237-04** `e2e-release3.yaml` encadeia os três (e os fluxos da Release 2 que continuam valendo), sem depender da ordem de execução anterior (cada fluxo prepara a própria massa).

### Rodar no CI
- **RQ-T237-05** O `e2e-mobile.yml` sobe PostgreSQL, backend `demo` e emulador e executa `e2e-release3.yaml`; falha o job se qualquer passo falhar; timeout e retentativa registrados.
- **RQ-T237-06** Fluxo estável: três execuções verdes consecutivas.

### Capturas
- **RQ-T237-07** Cada fluxo tira capturas (`takeScreenshot`) dos passos principais; o CI as publica como artefato e **uma cópia versionada** fica em `docs/imagens/mobile-release3/` com a descrição em `docs/sprint5/e2e-mobile-release3.md` (comando, data, link do run, resultado).

## 5. Contrato, regras e códigos de erro

Fluxos do app (T175, T191, T198); dados da seção 8 das convenções.

## 6. Testes

Maestro no emulador do CI e localmente; evidência no repositório.

## 7. Critérios de aceite

- [ ] O fluxo Maestro cobre a conta de dois papéis, a decisão de reagendamento e a retirada imediata.
- [ ] Roda no emulador do CI.
- [ ] As capturas estão no repositório.

## 8. Cuidados e fora de escopo

- O app não guarda a retirada de volta: recriar o banco entre execuções.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- Estratégia de testes (seção 7): “Cobertura mínima de **80% das linhas do código de negócio do backend**”, “Testes automatizados de componentes nas interfaces web e mobile” e “Pelo menos um fluxo E2E automatizado na web e um no mobile”.
- Entregas (seção 10): “Os requisitos de releases anteriores devem continuar funcionando.” Vale para RF01 a RF31.

### 9.2 Critério de aceite do PBI (planejamento)

> RF01 a RF31 passam na regressão; a migração preserva os dados de um banco da Release 2; há E2E na web e no app; a cobertura de linhas do código de negócio do backend está em 80% ou mais; o sistema sobe em clone limpo; os defeitos críticos estão corrigidos.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T237 · E2E Mobile no CI.** Primeiro amplie o fluxo Maestro com a conta de dois papéis, a decisão de reagendamento e a retirada imediata. Depois rode no emulador do CI. Por fim, guarde as capturas geradas no repositório.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
