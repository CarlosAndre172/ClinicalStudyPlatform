# T207 · Regra de correção

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 4h · **Prazo:** Qua 20/01  
> **Depende de:** T206  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Implementar a regra de correção: o primeiro registro não pede justificativa; depois de existir resultado, alterar exige justificativa (400 `JUSTIFICATIVA_OBRIGATORIA`), o novo valor passa pelas regras da avaliação (T201), valor atual e histórico são gravados na mesma transação com proteção contra correções simultâneas, e estudo encerrado e participante retirado continuam recusando.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `ResultadoAtividadeService.registrar` (PUT) cria (201) ou edita (200) um resultado; a ordem de verificação existente é 404 → `ESTUDO_ENCERRADO` → `PARTICIPANTE_RETIRADO` → `VISITA_NAO_REALIZADA` → regras da categoria.
- Ajuste 19: o `PUT` continua sendo o **único** caminho de escrita; recebe `justificativa` opcional e a exige quando o resultado já existe.
- `RegraValorNumerico` e `RegraDefinicaoAvaliacao` vêm da T201; a ordem de bloqueio é conta → participação → visita agendada → solicitação (a correção bloqueia a visita agendada e o resultado).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/CorrecaoResultadoService.java` | Criar | Regra da correção |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ResultadoAtividadeService.java` | Alterar | Delega a edição à correção |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ResultadoRequest.java` | Alterar | `justificativa` opcional (5 a 500) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ResultadoAtividadeResponse.java` | Alterar | `corrigido` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/ResultadoAtividadeRepository.java` | Alterar | Busca com `PESSIMISTIC_WRITE` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/CorrecaoResultadoServiceTest.java` | Criar | Regra |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T207-NN`) precisam estar atendidos para a task ser concluída.

### Primeiro registro e correção
- **RQ-T207-01** Se **não existe** resultado para (visita agendada, atividade): cria (201), **sem justificativa** (se enviada, é ignorada), sem `CorrecaoResultado`.
- **RQ-T207-02** Se **existe**: o `PUT` é uma **correção**; exige `justificativa` de 5 a 500 caracteres (sem contar espaços nas pontas) → senão 400 `JUSTIFICATIVA_OBRIGATORIA`; resposta 200 com `corrigido: true`.
- **RQ-T207-03** Valor novo **igual** ao atual (após a normalização canônica): 200 sem criar registro e sem exigir justificativa (nada mudou); a resposta mantém `corrigido` conforme já houver correções.

### Validação do novo valor
- **RQ-T207-04** O novo valor passa pelas **mesmas regras da avaliação** (T201), usando a definição da **versão do resultado** (a partir da T214): `CAMPO_OBRIGATORIO`, `VALOR_NAO_NUMERICO`, `CASAS_DECIMAIS_EXCEDIDAS`, `VALOR_FORA_DOS_LIMITES`.
- **RQ-T207-05** Ordem: 404 → `ESTUDO_ENCERRADO` → `PARTICIPANTE_RETIRADO` → `VISITA_NAO_REALIZADA` → regras da categoria → `CAMPO_OBRIGATORIO` → número → casas → limites → `JUSTIFICATIVA_OBRIGATORIA` (seção 5 das convenções).

### Transação e concorrência
- **RQ-T207-06** Valor atual e `CorrecaoResultado` (valor anterior, novo, justificativa, autor, data) são gravados **na mesma transação**; falha em qualquer um desfaz os dois.
- **RQ-T207-07** Duas correções simultâneas do mesmo resultado: o resultado é bloqueado com `PESSIMISTIC_WRITE` (projeção de id antes do bloqueio); a segunda lê o valor já corrigido como **valor anterior** e as duas ficam no histórico em ordem, sem perda e sem 500.

### Recusas existentes
- **RQ-T207-08** Estudo `ENCERRADO` → 409 `ESTUDO_ENCERRADO`; participação `RETIRADO` → 409 `PARTICIPANTE_RETIRADO`; visita não realizada → 409 `VISITA_NAO_REALIZADA`, **inclusive para correção** (como hoje para qualquer edição).
- **RQ-T207-09** Autor = conta autenticada; só pesquisador do estudo escreve (T208).

## 5. Contrato, regras e códigos de erro

Ajuste 19, regra 10 do planejamento; `ResultadoRequest.justificativa` e `ResultadoAtividadeResponse.corrigido` (seção 4.2); códigos da seção 5.

## 6. Testes

Serviço: criação sem justificativa, correção com e sem justificativa (4 e 5 caracteres, 500 e 501), valor igual, valor fora do limite, estudo encerrado, retirado, atomicidade. Concorrência e endpoint: T211.

## 7. Critérios de aceite

- [ ] O primeiro registro não pede justificativa e toda alteração posterior pede.
- [ ] Valor atual e histórico gravados juntos, com proteção contra correções simultâneas.
- [ ] Estudo encerrado e participante retirado continuam recusando.

## 8. Cuidados e fora de escopo

- Não criar endpoint de escrita novo (ajuste 19).
- O valor anterior é lido **depois** do bloqueio, não antes.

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

> **T207 · Regra de correção.** Primeiro separe o primeiro registro da correção: depois de existir resultado, alterar exige justificativa (400 JUSTIFICATIVA_OBRIGATORIA). Depois valide o novo valor pelas regras da avaliação (T201). Em seguida grave o valor atual e o histórico na mesma transação, protegendo contra duas correções simultâneas. Por fim, recuse estudo encerrado e participante retirado como hoje.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
