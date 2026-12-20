# T171 · Modelo e migration dos vínculos por estudo

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 5h · **Prazo:** Qua 16/12  
> **Depende de:** T241  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar o modelo do vínculo conta + estudo + papel, a migration que o cria e a que o preenche com os dados existentes, e liberar a mesma conta para participar de estudos diferentes. Nenhuma conta pode perder o acesso que tem hoje.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `candidatos.usuario_id` tem o índice único `uk_candidatos_usuario` (`V6_24_1`), que impede a mesma conta em dois estudos. Como `Candidato` já é por estudo, o par `(usuario_id, estudo_id)` é a unicidade correta.
- `Estudo.responsavel` (conta PESQUISADOR) e `Candidato.usuario` com `Participacao` são as fontes do preenchimento. Hoje **qualquer** pesquisador lê e escreve em qualquer estudo (`Permissoes.LEITURA` e `ESCRITA_PLANEJAMENTO` são globais), por isso o ajuste 3 das convenções cria o vínculo de todos os pesquisadores.
- `MigracaoSeguraTest` e `FlywayMigrationIntegrationTest` são o modelo de teste de migration (banco vazio e banco populado até a versão anterior). Os testes rodam em H2 no modo PostgreSQL e o job `Backend (testes no PostgreSQL)` repete no PostgreSQL real.
- Não há função de UUID em SQL comum aos dois bancos: o preenchimento é uma migration Java (ajuste 1).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/PapelVinculo.java` | Criar | `PESQUISADOR`, `PARTICIPANTE` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/VinculoEstudo.java` | Criar | Entidade `vinculos_estudo` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/VinculoEstudoRepository.java` | Criar | Consultas por conta, por estudo e por papel |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/CandidatoRepository.java` | Alterar | `existsByUsuarioIdAndEstudoId` (a regra nova da T174) |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_33_1__study_memberships.sql` | Criar | Tabela, restrições e troca do índice de candidatos |
| `backend/ClinicalStudyPB/src/main/java/db/migration/V8_33_2__BackfillStudyMemberships.java` | Criar | Preenchimento idempotente (Flyway `BaseJavaMigration`) |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/MigracaoVinculosTest.java` | Criar | Banco vazio, banco populado e repetição |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RegrasDeContaIntegrationTest.java` | Alterar | A unicidade passa a ser por conta e estudo |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T171-NN`) precisam estar atendidos para a task ser concluída.

### Modelo
- **RQ-T171-01** `PapelVinculo` com `PESQUISADOR` e `PARTICIPANTE`, separado de `PerfilUsuario` (o perfil continua global na conta).
- **RQ-T171-02** `VinculoEstudo` (tabela `vinculos_estudo`): `id` UUID, `usuario` e `estudo` (`ManyToOne` LAZY, obrigatórios), `papel` (`EnumType.STRING`, 20), `criadoPor` (opcional: nulo quando criado pela migration) e `criadoEm`.
- **RQ-T171-03** `VinculoEstudoRepository` com `existsByUsuarioIdAndEstudoId`, `findByUsuarioId`, `findByEstudoId` e `countByEstudoIdAndPapel`, todos por projeção ou `join fetch` do que a tela precisa (sem `N+1`).

### Migration `V8_33_1__study_memberships.sql`
- **RQ-T171-04** Criar `vinculos_estudo` com `UNIQUE (usuario_id, estudo_id)`, `CHECK (papel IN ('PESQUISADOR', 'PARTICIPANTE'))`, FKs `ON DELETE RESTRICT` e índice por `estudo_id`.
- **RQ-T171-05** Trocar o índice: `DROP INDEX IF EXISTS uk_candidatos_usuario` e `CREATE UNIQUE INDEX IF NOT EXISTS uk_candidatos_usuario_estudo ON candidatos (usuario_id, estudo_id)`. Vários candidatos sem conta (`usuario_id` nulo) continuam permitidos.
- **RQ-T171-06** A migration é compatível com H2 (modo PostgreSQL) e PostgreSQL: sem `gen_random_uuid()`, sem índice parcial, sem `ON DELETE CASCADE`.

### Preenchimento `V8_33_2__BackfillStudyMemberships`
- **RQ-T171-07** Para cada **conta ativa de perfil PESQUISADOR** e cada **estudo**, criar o vínculo `PESQUISADOR` (ajuste 3 das convenções, a confirmar no Planning). O responsável do estudo está incluído.
- **RQ-T171-08** Para cada candidato com `usuario_id` e participação, criar o vínculo `PARTICIPANTE` da conta no estudo do candidato.
- **RQ-T171-09** Se uma conta cair nos dois papéis no mesmo estudo (dado improvável, porque o vínculo de participante exigia perfil PARTICIPANTE), manter o `PARTICIPANTE`, registrar um aviso no log e **não** derrubar a migration.
- **RQ-T171-10** Idempotente: só insere o que falta (consulta por `(usuario_id, estudo_id)` antes de cada `INSERT`); rodar duas vezes não duplica nem falha. `criado_por_id` nulo e `criado_em` com a hora da execução.

### Conferência
- **RQ-T171-11** Em um banco populado pela Sprint 4 (perfil `demo`), conferir as contagens: vínculos PESQUISADOR = contas pesquisadoras ativas × estudos; vínculos PARTICIPANTE = candidatos com conta e participação; **nenhuma conta** que lia ou escrevia antes fica sem o vínculo equivalente.
- **RQ-T171-12** Banco vazio também sobe, e o Hibernate (`ddl-auto=validate`) aceita as entidades novas.
- **RQ-T171-13** Registrar no Pull Request as contagens antes e depois, e a consulta SQL de conferência usada.

## 5. Contrato, regras e códigos de erro

Sem endpoint nesta task. Tabelas e migrations: seção 6 das convenções; ajustes 1, 3 e 4.

## 6. Testes

`MigracaoVinculosTest`: (a) banco vazio; (b) banco populado até a `V7_30_1`, com pesquisadores, estudos, candidatos com conta e um caso de conta nos dois papéis, conferindo as contagens e a idempotência (chamar o preenchimento de novo); (c) o índice novo aceita a mesma conta em dois estudos e recusa a mesma conta duas vezes no mesmo estudo; (d) conta inativa não recebe vínculo. Ajustar `RegrasDeContaIntegrationTest` e `ContaParticipanteConcorrenciaTest`, que presumiam uma conta por candidato no sistema inteiro. Rodar no PostgreSQL do CI.

## 7. Critérios de aceite

- [ ] A migration cria a tabela, troca o índice e preenche os vínculos sem perder nenhum acesso.
- [ ] Rodar duas vezes não duplica vínculos; banco vazio e banco da Sprint 4 sobem.
- [ ] Testes de migration verdes no H2 e no PostgreSQL.

## 8. Cuidados e fora de escopo

- Não gerar UUID em SQL: use a migration Java.
- Não criar o índice novo depois de remover o antigo em migrations separadas: se a segunda falhar, o banco fica sem unicidade.
- A regra de negócio do vínculo (perfil × papel, papel conflitante) é da T174; aqui só o modelo e os dados.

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
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T171 · Modelo e migration dos vínculos por estudo.** Primeiro crie a entidade VinculoEstudo com conta, estudo, papel (PESQUISADOR ou PARTICIPANTE), quem criou e quando, com unicidade de conta e estudo. Depois escreva a migration V8_33_1__study_memberships.sql, que cria a tabela e a preenche a partir dos dados existentes: o responsável de cada estudo vira PESQUISADOR, e cada candidato incluído com conta vinculada vira PARTICIPANTE. Em seguida revise a restrição de conta única por candidato (V6_24_1), para a mesma conta poder participar de estudos diferentes. Por fim, rode a migração em um banco populado pela Sprint 4 e confira que nenhuma conta perdeu acesso.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
