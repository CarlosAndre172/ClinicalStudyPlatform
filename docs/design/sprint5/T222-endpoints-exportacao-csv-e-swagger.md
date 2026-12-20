# T222 · Endpoints, exportação CSV e Swagger

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 3h · **Prazo:** Seg 01/02  
> **Depende de:** T221  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Aceitar os mesmos parâmetros (`de`, `ate`, `situacao`) no painel, no relatório e nos dois CSV, recusar período invertido e situação inválida e atualizar o contrato e o Swagger.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `PainelController.painelDoEstudo` não tem parâmetros; `RelatorioController` aceita `de` e `ate` nos três endpoints (`/relatorio`, `/relatorio/recrutamento.csv`, `/relatorio/acompanhamento.csv`).
- `GET /api/paineis/estudos` (visão geral) **não** recebe filtro: é um resumo de pendências.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/PainelController.java` | Alterar | Parâmetros no painel do estudo |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/RelatorioController.java` | Alterar | `situacao` nos três endpoints |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/FiltroDeAcompanhamentoBinder.java` | Criar | Conversão e validação dos parâmetros |
| `docs/api/openapi-sprint5.yaml` | Alterar | Parâmetros e `PARAMETRO_INVALIDO` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ContratoOpenApiSprint5Test.java` | Alterar | Parâmetros dos quatro endpoints |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/FiltrosEndpointTest.java` | Criar | Status e mensagens |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T222-NN`) precisam estar atendidos para a task ser concluída.

### Parâmetros
- **RQ-T222-01** `GET /api/estudos/{id}/painel`, `GET .../relatorio`, `GET .../relatorio/recrutamento.csv` e `GET .../relatorio/acompanhamento.csv` aceitam `de` e `ate` (ISO `yyyy-MM-dd`) e `situacao` repetível (`?situacao=REALIZADA&situacao=CANCELADA`), todos opcionais.
- **RQ-T222-02** O filtro é construído por **um único componente** (`FiltroDeAcompanhamentoBinder`) usado pelos quatro endpoints.
- **RQ-T222-03** Os dois CSV respeitam os mesmos filtros e trazem **só os dados filtrados**, sem linha de comentário (compatível com planilhas); o nome do arquivo e as colunas da Sprint 4 não mudam (as colunas `versao` e `unidade` da T217 vão ao final).

### Validação
- **RQ-T222-04** Período invertido (`de` > `ate`) → 400 `PARAMETRO_INVALIDO` ("A data inicial não pode ser depois da data final"); data mal formada → 400 `PARAMETRO_INVALIDO`; `situacao` desconhecida → 400 `PARAMETRO_INVALIDO` listando os valores aceitos; `situacao` repetida igual é tolerada (conjunto).
- **RQ-T222-05** Perfis e autorização não mudam: leitura para pesquisador e coordenador **com vínculo no estudo** (404 sem vínculo).

### Contrato
- **RQ-T222-06** Os quatro endpoints ganham os parâmetros no OpenAPI (tipo, exemplo, repetível) e o erro `PARAMETRO_INVALIDO`; o Swagger é conferido; o contrato de compatibilidade garante que as chamadas sem parâmetros continuam válidas.

## 5. Contrato, regras e códigos de erro

Ajuste 21; erro `PARAMETRO_INVALIDO` (seção 5).

## 6. Testes

Endpoint: cada parâmetro isolado e combinados, repetição de `situacao`, período invertido, data inválida, situação desconhecida, CSV filtrado; contrato e Swagger.

## 7. Critérios de aceite

- [ ] Os quatro endpoints aceitam os mesmos parâmetros.
- [ ] Período invertido e situação inválida são recusados com 400.
- [ ] Contrato e Swagger atualizados.

## 8. Cuidados e fora de escopo

- A visão geral dos estudos não recebe filtro.
- Não mudar o formato dos CSV sem filtro.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T222 · Endpoints, exportação CSV e Swagger.** Primeiro aceite os mesmos parâmetros no painel, no relatório e nos dois CSV. Depois recuse período invertido e situação inválida. Por fim, atualize o contrato e o Swagger.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
