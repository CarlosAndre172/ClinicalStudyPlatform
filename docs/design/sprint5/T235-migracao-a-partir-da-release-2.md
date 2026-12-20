# T235 · Migração a partir da Release 2

> **Sprint 5** · PBI-42 · Qualidade, regressão e preparação da entrega  
> **Responsável:** I1 · **Estimativa:** 5h · **Prazo:** Qui 11/02  
> **Depende de:** T233  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Provar que a versão nova sobe sobre o banco da Release 2 sem perder dados: montar um PostgreSQL com o esquema e os dados da tag `release2`, aplicar as migrations novas, conferir as contagens antes e depois, automatizar a verificação no CI e documentar como voltar atrás com o backup.

## 2. Contexto: o que já existe e deve ser reaproveitado

- As migrations `V8_33_1` a `V8_41_1` mexem em constraints e dados existentes (vínculos preenchidos a partir de candidatos e responsáveis, `uk_candidatos_usuario` trocada, versões de definição, `chk_candidatos_situacao` recriado); o teste de cada PBI usou massa própria, não o banco real da Release 2.
- Tag `release2` no repositório; `docker compose` sobe o PostgreSQL; `ci.yml` já tem job com PostgreSQL.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `scripts/migracao/montar-banco-release2.sh` | Criar | Sobe o PostgreSQL com o esquema e os dados da `release2` |
| `scripts/migracao/contagens.sql` | Criar | Consultas de contagem antes e depois |
| `scripts/migracao/verificar-migracao.sh` | Criar | Antes → migrar → depois → comparar |
| `.github/workflows/migracao-release2.yml` | Criar | Job no CI |
| `docs/sprint5/migracao-release2.md` | Criar | Procedimento, resultados e retorno |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/MigracaoDaRelease2Test.java` | Criar | Versão de teste com Testcontainers, se o CI permitir |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T235-NN`) precisam estar atendidos para a task ser concluída.

### Montar o banco da Release 2
- **RQ-T235-01** Um script monta, com a **tag `release2`** (checkout em diretório separado), o PostgreSQL com o esquema (`flyway migrate` até a `V7_30_1`) e os dados da demonstração e de uma massa maior (>= 1.000 candidatos, >= 5.000 visitas, resultados, retiradas e pedidos) gerada de forma determinística.
- **RQ-T235-02** O banco montado é guardado como **dump** reutilizável pelo CI (artefato ou imagem), com a versão e a data.

### Subir a versão nova e conferir
- **RQ-T235-03** Subir a aplicação nova (ou só `flyway migrate`) sobre o banco da Release 2 e conferir **antes e depois**: contagem de **contas**, **estudos**, **candidatos**, **participações**, **visitas agendadas**, **resultados**, **solicitações** e **retiradas** (iguais); **vínculos** (um PESQUISADOR por estudo com responsável, todos os PESQUISADOR em todos os estudos existentes — ajuste 3 —, um PARTICIPANTE por candidato incluído com conta); definições (uma `TEXTO` por atividade de avaliação) e versões (uma por definição); **nenhuma conta perdeu acesso** (login e `/api/auth/me` das contas de cada perfil).
- **RQ-T235-04** Confirmar que `uk_candidatos_usuario_estudo` substituiu a restrição antiga sem violar dados e que nenhum resultado ficou com `versao_definicao_id` nulo antes da `V8_39_2`.
- **RQ-T235-05** A comparação falha o job quando **qualquer** contagem muda ou quando uma conta perde acesso.

### Automatizar no CI
- **RQ-T235-06** Workflow `migracao-release2.yml` roda a verificação em cada Pull Request que altere `db/migration/**` e no `push` para `develop`/`main`; o relatório (contagens antes e depois) fica como artefato.

### Voltar atrás
- **RQ-T235-07** `docs/sprint5/migracao-release2.md` documenta o **retorno**: backup completo (`pg_dump -Fc`) **antes** de migrar, parar a aplicação, restaurar (`pg_restore --clean`), reiniciar a versão da Release 2 e conferir; explica por que as migrations **não têm "down"** (Flyway Community), o tempo medido e o que se perde no retorno (tudo o que foi gravado depois da migração).
- **RQ-T235-08** Testar o retorno **uma vez de verdade** e registrar o comando e o resultado.

## 5. Contrato, regras e códigos de erro

Seção 6 das convenções (banco), ajustes 2, 3, 20.

## 6. Testes

A própria verificação (`verificar-migracao.sh`) é o teste; rodar localmente e no CI; registrar as contagens do caso real.

## 7. Critérios de aceite

- [ ] A migração sobre o banco da Release 2 foi executada e as contagens antes e depois conferem.
- [ ] A verificação roda no CI.
- [ ] O procedimento de volta com o backup está documentado e foi testado.

## 8. Cuidados e fora de escopo

- A massa é fictícia; nunca usar dado real.
- O dump não vai para o Git se for grande: guardar como artefato e documentar como regerar.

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

> **T235 · Migração a partir da Release 2.** Primeiro monte um banco PostgreSQL com o esquema e os dados da tag release2. Depois suba a versão nova sobre ele e confira contagens de contas, vínculos, visitas, resultados e retiradas antes e depois. Em seguida automatize essa verificação no CI. Por fim, documente como voltar atrás com o backup.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
