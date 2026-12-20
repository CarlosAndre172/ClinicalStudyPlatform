# T206 · Modelo e migration do histórico de correções

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 2h · **Prazo:** Qua 20/01  
> **Depende de:** T205  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar o histórico de correções de resultado (`CorrecaoResultado`) como registro imutável, com a migration `V8_38_1__result_corrections.sql`, e registrar que as alterações anteriores à Sprint 5 não têm valor anterior guardado.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `ResultadoAtividade` (Sprint 3): `PUT /api/visitas-agendadas/{id}/resultados/{acaoId}` cria ou **sobrescreve** o valor sem deixar rastro; `atualizado_em` é a única pista.
- O histórico é imutável (só `INSERT`): sem atualização nem exclusão, como `HistoricoStatusEstudo` e `RetiradaParticipacao`.
- `versao_definicao_id` é opcional na `V8_38_1` e passa a ser preenchida na T214 (ajuste 20).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/CorrecaoResultado.java` | Criar | Entidade imutável |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/CorrecaoResultadoRepository.java` | Criar | Consulta por resultado, em ordem |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_38_1__result_corrections.sql` | Criar | Tabela `correcoes_resultado` |
| `docs/sprint5/correcoes-de-resultado.md` | Criar | Regra, imutabilidade e limite do histórico anterior |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoResultadoRepositoryTest.java` | Criar | Imutabilidade e ordem |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T206-NN`) precisam estar atendidos para a task ser concluída.

### Modelo
- **RQ-T206-01** `CorrecaoResultado` com `id` (UUID), `resultado_id` (FK `resultados_atividade`, `ON DELETE RESTRICT`), `valor_anterior` e `valor_novo` (texto, `NOT NULL`), `justificativa` (5 a 500, `NOT NULL`), `autor_id` (FK `usuarios`), `criado_em` e `versao_definicao_id` (opcional, FK).
- **RQ-T206-02** Entidade **sem setters** e com `@Immutable` (Hibernate): nenhuma atualização nem exclusão. A consulta devolve em ordem cronológica por `criado_em` e, em empate, por um contador sequencial (`ordem`) para a ordem ser determinística.
- **RQ-T206-03** `CHECK (valor_anterior <> valor_novo)`: correção sem mudança não gera registro (a T207 recusa antes).

### Migration `V8_38_1__result_corrections.sql`
- **RQ-T206-04** Cria a tabela e os índices por `resultado_id` e por `(autor_id)`. **Não** preenche nada: não há valor anterior guardado para o que foi alterado antes da Sprint 5.
- **RQ-T206-05** Compatível com H2 (modo PostgreSQL) e PostgreSQL.

### Limite do histórico anterior
- **RQ-T206-06** Registrar em `docs/sprint5/correcoes-de-resultado.md` que as alterações **anteriores** à Sprint 5 não têm valor anterior guardado: o histórico começa na implantação; a tela mostra "Histórico disponível a partir de {data da implantação}" quando o resultado tem `atualizado_em` posterior à criação mas nenhuma correção registrada.
- **RQ-T206-07** Documentar como a data da implantação é obtida (data da `V8_38_1` na tabela `flyway_schema_history`) sem criar configuração nova.

## 5. Contrato, regras e códigos de erro

Seção 6 das convenções (banco), ajuste 19; regra 10 do planejamento.

## 6. Testes

Teste de repositório: gravar e ler em ordem; tentar `UPDATE`/`DELETE` pelo repositório falha (entidade imutável); CHECK de valores iguais; migração em banco populado sem alterar `resultados_atividade`.

## 7. Critérios de aceite

- [ ] A tabela de correções existe, é imutável e guarda valor anterior, novo, justificativa, autor e data.
- [ ] A ausência de histórico anterior está documentada.

## 8. Cuidados e fora de escopo

- Nunca expor `DELETE` nem `save` de entidade existente no repositório.
- Não reconstruir correções antigas: seria inventar dado.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF27** (interface Web; requisitos relacionados: RF03, RF14, RF15, RF26): “Permitir corrigir resultados de avaliações mediante justificativa, preservando os valores anteriores e identificando o responsável pela alteração.”

### 9.2 Critério de aceite do PBI (planejamento)

> só usuários autorizados corrigem; a justificativa é obrigatória; cada alteração registra valor anterior, novo valor, autor e data; o novo valor respeita as regras da avaliação; a consulta mostra o valor atual e permite ver o histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 10 | RF27: só o pesquisador do estudo corrige resultados; o primeiro registro não pede justificativa e toda alteração posterior pede (5 a 500 caracteres). Estudo encerrado continua bloqueado | T206 a T210 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T206 · Modelo e migration do histórico de correções.** Primeiro crie a entidade CorrecaoResultado com resultado, valor anterior, valor novo, justificativa, autor e data, sem atualização nem exclusão. Depois escreva a migration V8_38_1__result_corrections.sql. Por fim, registre que alterações anteriores não têm valor anterior guardado.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
