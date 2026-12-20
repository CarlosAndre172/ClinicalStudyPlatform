# T234 · Dados de demonstração consolidados

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 3h · **Prazo:** Qui 11/02  
> **Depende de:** T233  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Rodar juntos, em banco vazio, os scripts de demonstração de todas as Sprints, corrigir os conflitos entre eles, confirmar que executar duas vezes não duplica dados e atualizar a tabela de contas fictícias, incluindo a conta com dois papéis.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Os dados de demonstração estão em `db/demo` (`R__demo_*`, repetíveis do Flyway) e carregam com o perfil `demo`; cada Sprint acrescentou os seus (Sprint 5: `R__demo_33` a `R__demo_41` e a conta `demo.doispapeis@clinicalstudy.test`, seção 8 das convenções).
- Cada PBI testou o seu script sozinho; falta provar o conjunto: chaves, e-mails, códigos de candidato e datas relativas que possam colidir.
- O README principal tem a tabela de contas de demonstração (perfil, e-mail, uso).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/resources/db/demo/` | Alterar | Ajuste de conflitos entre scripts |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoConsolidadaTest.java` | Criar | Todos os scripts em banco vazio, duas vezes |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoSolicitacoesTest.java` | Conferir | Dados antigos continuam válidos |
| `README.md` | Alterar | Tabela de contas fictícias |
| `docs/sprint5/demonstracao-consolidada.md` | Criar | Contagens esperadas e ordem dos scripts |
| `.github/workflows/ci.yml` | Alterar | Passo que sobe o perfil `demo` duas vezes |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T234-NN`) precisam estar atendidos para a task ser concluída.

### Execução conjunta
- **RQ-T234-01** Em **banco vazio** (H2 e PostgreSQL), subir a aplicação com o perfil `demo` e carregar **todos** os `R__demo_*` das Sprints 1 a 5 em ordem; nenhum erro de Flyway, de chave única, de CHECK ou de FK.
- **RQ-T234-02** `DemoConsolidadaTest` conta, por tabela, as linhas esperadas depois da primeira carga (contas, estudos, candidatos, participações, visitas, resultados, solicitações, vínculos, versões, correções, lista de espera) e guarda as contagens em `docs/sprint5/demonstracao-consolidada.md`.

### Conflitos e idempotência
- **RQ-T234-03** Corrigir qualquer conflito encontrado (e-mail, código `CAND-nnn`, título de estudo, id fixo) **nos scripts da Sprint 5** sempre que possível, nunca reescrever script de Sprint anterior que já foi liberado sem justificar no Pull Request; preservar a faixa de ids `d8500000-0000-4000-8000-00000000PPNN`.
- **RQ-T234-04** **Rodar duas vezes** (reiniciar com o mesmo banco e recarregar os scripts repetíveis) **não duplica** nenhuma linha: as contagens da segunda carga são **iguais** às da primeira.
- **RQ-T234-05** Datas relativas (`current_date`) continuam produzindo dados válidos em qualquer dia (visita futura continua futura, janela continua aberta).

### Contas fictícias
- **RQ-T234-06** Atualizar a tabela de contas do README: administrador, coordenador, pesquisador, participante, **`demo.doispapeis@clinicalstudy.test`** (perfil PESQUISADOR com vínculo PARTICIPANTE em um estudo e PESQUISADOR em outro — a conta com dois papéis) e as contas de apoio das demonstrações; senha de demonstração única e fictícia, **nunca** reutilizada fora da demonstração.
- **RQ-T234-07** Cada conta lista o estudo onde ela serve para o roteiro (T247).

## 5. Contrato, regras e códigos de erro

Seção 8 das convenções (dados de demonstração).

## 6. Testes

`DemoConsolidadaTest`: carga em banco vazio, contagens, segunda carga com as mesmas contagens, login de cada conta da tabela. O passo equivalente roda no CI.

## 7. Critérios de aceite

- [ ] Todos os scripts rodam juntos em banco vazio sem erro.
- [ ] Rodar duas vezes não duplica dados.
- [ ] A tabela de contas inclui a conta com dois papéis.

## 8. Cuidados e fora de escopo

- Senhas e dados são fictícios; não colocar dado real de pessoa.
- Não renomear scripts já aplicados: o Flyway recusaria o checksum.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- Estratégia de testes (seção 7): “Cobertura mínima de **80% das linhas do código de negócio do backend**”, “Testes automatizados de componentes nas interfaces web e mobile” e “Pelo menos um fluxo E2E automatizado na web e um no mobile”.
- Entregas (seção 10): “Os requisitos de releases anteriores devem continuar funcionando.” Vale para RF01 a RF31.

### 9.2 Critério de aceite do PBI (planejamento)

> RF01 a RF31 passam na regressão; a migração preserva os dados de um banco da Release 2; há E2E na web e no app; a cobertura de linhas do código de negócio do backend está em 80% ou mais; o sistema sobe em clone limpo; os defeitos críticos estão corrigidos.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T234 · Dados de demonstração consolidados.** Primeiro rode juntos os scripts de demonstração de todas as Sprints em banco vazio. Depois corrija conflitos e confirme que rodar duas vezes não duplica dados. Por fim, atualize a tabela de contas fictícias, incluindo a conta com dois papéis.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
