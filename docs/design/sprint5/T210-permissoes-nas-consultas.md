# T210 · Permissões nas consultas

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 2h · **Prazo:** Sex 22/01  
> **Depende de:** T208  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Garantir que o app não expõe o histórico de correções nem os autores ao participante, e revisar painel e relatório para usarem sempre o valor atual, registrando os ajustes.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `MinhasVisitasService` e `MeController` entregam ao app as visitas e os resultados do participante; `PainelService`/`RelatorioService` agregam resultados e `ExportadorCsv` exporta.
- O participante vê o próprio resultado atual; a correção e quem a fez são dados do estudo.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/MinhasVisitasService.java` | Conferir | Resultados do app sem `corrigido`, histórico ou autor |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/MinhaVisitaResponse.java` | Conferir | Campos expostos |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/PainelService.java` | Conferir | Valor atual |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/RelatorioService.java` | Conferir | Valor atual |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ExportadorCsv.java` | Conferir | Valor atual |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecoesNaoExpostasAoParticipanteTest.java` | Criar | Resposta do app sem histórico |
| `docs/sprint5/correcoes-de-resultado.md` | Alterar | Seção "Onde o valor aparece" |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T210-NN`) precisam estar atendidos para a task ser concluída.

### App
- **RQ-T210-01** Conferir por teste que **nenhuma** resposta do app (`/api/me/**`) traz `corrigido`, `justificativa`, `valorAnterior`, nomes de autor ou a lista de correções, e que `GET .../correcoes` responde 403 ao participante.
- **RQ-T210-02** O participante continua vendo o valor **atual** do resultado (e a unidade) como hoje.

### Painel e relatório
- **RQ-T210-03** Conferir que painel, relatório e CSV usam **sempre o valor atual** do resultado e nunca somam ou listam valores anteriores; a quantidade de resultados não muda com as correções.
- **RQ-T210-04** Teste: resultado corrigido duas vezes aparece uma vez, com o último valor.

### Registro
- **RQ-T210-05** Registrar os ajustes feitos (se houver) em `docs/sprint5/correcoes-de-resultado.md`, listando cada tela e endpoint onde o valor aparece e o que mostra.

## 5. Contrato, regras e códigos de erro

Operação 9 (leitura só do pesquisador do estudo e coordenador); seção 4 das convenções.

## 6. Testes

`CorrecoesNaoExpostasAoParticipanteTest` com participante, resultado corrigido; comparação do JSON do app com a lista de campos permitidos. `RelatorioPainelConsistenciaTest` continua passando.

## 7. Critérios de aceite

- [ ] O app não expõe histórico nem autores.
- [ ] Painel e relatório usam o valor atual; ajustes registrados.

## 8. Cuidados e fora de escopo

- Task de conferência: só alterar código se o teste mostrar defeito.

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

> **T210 · Permissões nas consultas.** Primeiro confira que o app não expõe o histórico nem os autores ao participante. Depois revise painel e relatório para usarem sempre o valor atual. Por fim, registre os ajustes.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
