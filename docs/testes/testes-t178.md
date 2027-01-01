# Testes da T178 · Duração das visitas (RF23)

> Guia: [T178](../design/sprint5/T178-duracao-no-modelo-migration-e-dados-existentes.md)

## 1. Migração dos dados existentes

O teste `MigracaoDuracaoTest` aplica as migrations até a versão 7.30.1, carrega os dados de demonstração da Sprint 4 e migra até a V8_34_1. As linhas são comparadas antes e depois, preservando os valores das colunas originais.

| Banco | Tabela | Antes | Depois | Duração inicial |
|---|---|---:|---:|---:|
| H2 | `visitas_planejadas` | 10 | 10 | 60 min |
| H2 | `visitas_agendadas` | 18 | 18 | 60 min |
| PostgreSQL 16 | `visitas_planejadas` | 10 | 10 | 60 min |
| PostgreSQL 16 | `visitas_agendadas` | 18 | 18 | 60 min |

Nos dois bancos, a migration em banco vazio também foi aprovada. O banco recusou as durações 0, 1441 e nula e aceitou os limites 1 e 1440 nas duas tabelas.

## 2. Testes focalizados

| Verificação | Resultado |
|---|---|
| Modelo, duração e migration (H2) | 44 testes, 0 falhas, 0 erros |
| Serviço, agendamento e resposta da API (H2) | 110 testes, 0 falhas, 0 erros |
| Migration isolada após ajuste para PostgreSQL (H2) | 2 testes, 0 falhas, 0 erros |
| Migration, Flyway, agendamento e visitas (PostgreSQL 16.16) | 48 testes, 0 falhas, 0 erros |

Os resultados são de execuções focalizadas durante o desenvolvimento da T178; não representam a regressão completa da suíte.

## 3. Reprodução

Na pasta `backend/ClinicalStudyPB`, o teste específico da migration executa em H2 por padrão:

```cmd
mvnw.cmd "-Dtest=MigracaoDuracaoTest" test
```

Para executar no PostgreSQL, as variáveis de ambiente devem apontar para um banco exclusivo de testes, como no job `Backend (testes no PostgreSQL)` do CI:

```cmd
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/clinicalstudypb_test
set SPRING_DATASOURCE_USERNAME=postgres
set SPRING_DATASOURCE_PASSWORD=postgres
set SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver
mvnw.cmd "-Dtest=MigracaoDuracaoTest,FlywayMigrationIntegrationTest,AgendamentoEndpointTest,VisitaEndpointTest" test
```

O `MigracaoDuracaoTest` cria e remove um schema exclusivo por cenário no PostgreSQL. Os demais testes de integração usam o banco indicado pelas variáveis de ambiente; não devem ser executados sobre um banco de desenvolvimento ou produção com dados reais.

As linhas `T178 [PostgreSQL]` no log registram as contagens antes e depois para a evidência do Pull Request.
