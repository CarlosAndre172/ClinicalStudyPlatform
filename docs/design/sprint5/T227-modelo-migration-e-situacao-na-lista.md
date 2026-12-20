# T227 · Modelo, migration e situação na lista

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 4h · **Prazo:** Qui 04/02  
> **Depende de:** T226  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Acrescentar a situação `EM_ESPERA` ao candidato, criar a entrada da lista de espera (estudo, candidato, data e hora, responsável e encerramento por inclusão ou remoção), escrever a migration `V8_41_1__waiting_list.sql` ajustando o CHECK de situação e garantir uma única entrada ativa por candidato.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `SituacaoCandidato` tem seis valores (`CADASTRADO` … `INCLUIDO`) e a tabela `candidatos` tem `chk_candidatos_situacao` (V4) com essa lista; `Participacao` registra a inclusão (`ParticipacaoService.incluir`).
- Ajuste 22 das convenções: `EM_ESPERA` é a **sétima** situação; a unicidade da entrada ativa usa a coluna `chave_ativa` em uma `UNIQUE`, porque o H2 dos testes não aceita índice único parcial (mesma razão da Sprint 4).
- Regra 12 do planejamento: quem deixa de cumprir as condições sai da vez (T228).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/SituacaoCandidato.java` | Alterar | `EM_ESPERA` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/enums/SituacaoEntradaListaEspera.java` | Criar | `ATIVA`, `INCLUIDA`, `REMOVIDA` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/model/EntradaListaEspera.java` | Criar | Entidade |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/EntradaListaEsperaRepository.java` | Criar | Fila ordenada; ativa por candidato |
| `backend/ClinicalStudyPB/src/main/resources/db/migration/V8_41_1__waiting_list.sql` | Criar | Tabela e CHECK de situação |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ListaEsperaMigracaoTest.java` | Criar | Migração e unicidade |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T227-NN`) precisam estar atendidos para a task ser concluída.

### Situação do candidato
- **RQ-T227-01** `SituacaoCandidato` ganha `EM_ESPERA` ("candidato elegível e consentido aguardando vaga"). Passa a existir no CHECK e em **todo** `switch`/mapeamento de situação (resumos, painel, relatório, filtros de lista, tradução na web e no app).
- **RQ-T227-02** Transições: `CONSENTIDO → EM_ESPERA` (entra na lista); `EM_ESPERA → INCLUIDO` (inclusão pela vez); `EM_ESPERA → CONSENTIDO` (removido da lista) ou `→ ELEGIVEL`/`NAO_ELEGIVEL` quando a avaliação mudar (regra 12, T228).

### Entrada da lista
- **RQ-T227-03** `EntradaListaEspera`: `id`, `estudo_id`, `candidato_id`, `entrou_em` (data e hora), `responsavel_id` (conta que colocou na lista), `situacao` (`ATIVA`, `INCLUIDA`, `REMOVIDA`), `encerrada_em`, `encerrada_por_id`, `motivo_encerramento` (`INCLUIDO`, `REMOVIDO_PELO_COORDENADOR`, `PERDEU_ELEGIBILIDADE`, `PERDEU_CONSENTIMENTO`, `ESTUDO_ENCERRADO`) e `chave_ativa`.
- **RQ-T227-04** Entradas **nunca são apagadas**: encerrar muda a situação (histórico da fila).
- **RQ-T227-05** Ordem da fila: `entrou_em` crescente e, no empate, um contador sequencial (`ordem`, gerado no banco) — a posição é calculada, não gravada.

### Migration `V8_41_1__waiting_list.sql`
- **RQ-T227-06** Cria `entradas_lista_espera` com FKs `ON DELETE RESTRICT`, CHECK de `situacao` e de `motivo_encerramento`, `CHECK (situacao = 'ATIVA' OR encerrada_em IS NOT NULL)` e índice por `(estudo_id, situacao, entrou_em)`.
- **RQ-T227-07** **Recria** `chk_candidatos_situacao` acrescentando `EM_ESPERA` (derrubar e criar o CHECK; compatível com H2 e PostgreSQL); nenhum candidato existente muda de situação.

### Uma única entrada ativa por candidato
- **RQ-T227-08** `chave_ativa` recebe o `candidato_id` **somente enquanto a entrada está `ATIVA`** e `NULL` depois; `UNIQUE (chave_ativa)` impede duas entradas ativas do mesmo candidato (valores `NULL` repetem à vontade em H2 e PostgreSQL).
- **RQ-T227-09** A violação da unicidade vira 409 `CANDIDATO_JA_NA_LISTA` (nunca 500); o serviço checa antes e a restrição é a rede de segurança.

## 5. Contrato, regras e códigos de erro

Seção 6 das convenções (migration `V8_41_1`), ajuste 22 e `SituacaoEntradaListaEspera` (seção 7).

## 6. Testes

`ListaEsperaMigracaoTest`: migra banco populado sem alterar candidatos; `EM_ESPERA` aceito e valor inválido recusado pelo CHECK; duas entradas ativas do mesmo candidato recusadas; reentrada depois de encerrar é aceita.

## 7. Critérios de aceite

- [ ] `EM_ESPERA` existe no modelo e no CHECK.
- [ ] A entrada da lista guarda estudo, candidato, data e hora, responsável e encerramento.
- [ ] Só pode haver uma entrada ativa por candidato.

## 8. Cuidados e fora de escopo

- Atualizar todos os lugares que enumeram situações (painel, relatório, filtros, mocks, tradução).
- Não apagar entrada: o histórico da fila é parte do requisito de rastreio.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF29** (interface Web; requisitos relacionados: RF07, RF08, RF09, RF10, RF11): “Manter uma lista de espera de candidatos elegíveis e com consentimento registrado quando o estudo atingir o limite de vagas.”

### 9.2 Critério de aceite do PBI (planejamento)

> a entrada exige elegibilidade e consentimento; a lista é ordenada pela data de entrada; a inclusão é feita por usuário autorizado, na ordem; antes de incluir, o sistema verifica de novo as pré-condições do RF11; o candidato mantém o cadastro ao mudar de situação.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 12 | RF29: a entrada na lista exige elegibilidade e consentimento; a inclusão segue a ordem de entrada. Quem deixa de cumprir as pré-condições sai da vez, sem perder o cadastro | T227 a T231 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T227 · Modelo, migration e situação na lista.** Primeiro acrescente a situação EM_ESPERA ao candidato e crie a entrada da lista com estudo, candidato, data e hora, responsável e encerramento (incluído ou removido). Depois escreva a migration V8_41_1__waiting_list.sql ajustando o CHECK de situação. Por fim, garanta uma única entrada ativa por candidato.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
