# T214 · Criação de versão e versão vigente

> **Sprint 5** · PBI-39 · RF30 Versões das definições de avaliação  
> **Responsável:** I3 · **Estimativa:** 4h · **Prazo:** Ter 26/01  
> **Depende de:** T213  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Implementar a criação de nova versão a partir da vigente (com as validações da T201), fazer o registro novo usar a versão vigente no momento e a correção usar a versão do resultado, impedir a edição de versão anterior e tratar a criação simultânea de versões.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Depois da T213 a configuração vive em `VersaoDefinicaoAvaliacao`; a `DefinicaoAvaliacao` aponta a vigente.
- `RegraDefinicaoAvaliacao` e `RegraValorNumerico` (T201) validam a versão e o valor; `CorrecaoResultadoService` (T207) valida a correção.
- A partir daqui o `PUT .../definicao` da T200 (sem resultados) altera a **versão vigente enquanto ela não tem resultado**; com resultado o caminho é criar versão.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/DefinicaoAvaliacaoService.java` | Alterar | Criação de versão, vigente, bloqueio |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ResultadoAtividadeService.java` | Alterar | Registro novo na versão vigente |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/CorrecaoResultadoService.java` | Alterar | Correção na versão do resultado |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/DefinicaoAvaliacaoRepository.java` | Alterar | Bloqueio `PESSIMISTIC_WRITE` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/VersaoDefinicaoAvaliacaoRepository.java` | Alterar | Próximo número |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DefinicaoAvaliacaoServiceTest.java` | Alterar | Versões |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T214-NN`) precisam estar atendidos para a task ser concluída.

### Criar versão
- **RQ-T214-01** Cria a versão `n+1` **copiando** a vigente e aplicando as alterações enviadas, com as validações da T201 (`MINIMO_MAIOR_QUE_MAXIMO`, `UNIDADE_OBRIGATORIA`, tipo numérica só em avaliação clínica); a nova passa a ser a **vigente**.
- **RQ-T214-02** Nova versão sem nenhuma diferença em relação à vigente → 409 `VERSAO_SEM_ALTERACAO` (código novo, registrado na seção 5 das convenções); autor e data são gravados.
- **RQ-T214-03** Estudo `ENCERRADO` ou `CANCELADO` → 409 `ESTUDO_ENCERRADO`; só o pesquisador do estudo cria versão.

### Qual versão vale
- **RQ-T214-04** **Registro novo** (primeiro resultado da atividade numa visita) grava a versão **vigente no momento do registro** em `versao_definicao_id` e valida o valor por ela.
- **RQ-T214-05** **Correção** valida pelos limites e pela unidade da **versão do resultado** (não da vigente) e mantém a ligação do resultado.
- **RQ-T214-06** Resultado antigo **nunca** é revalidado nem religado à versão nova.

### Imutabilidade
- **RQ-T214-07** Versão **anterior** (não vigente) nunca é editável, e não existe exclusão de versão. A versão **vigente sem resultados** pode ser regravada pelo `PUT .../definicao` (como na T201), para não gerar versões vazias ao ajustar a configuração antes do primeiro uso.
- **RQ-T214-08** Quando a vigente já tem resultado, o `PUT` direto continua 409 `DEFINICAO_JA_UTILIZADA` e a mensagem orienta a usar `POST .../versoes`.

### Concorrência
- **RQ-T214-09** A definição é bloqueada (`PESSIMISTIC_WRITE`, projeção de id antes) para criar versão e para registrar o primeiro resultado; duas criações simultâneas geram `n+1` e `n+2` (nunca duas `n+1`); a unicidade `(definicao_id, numero)` do banco é a rede de segurança (violação vira 409, não 500).
- **RQ-T214-10** Registro de resultado simultâneo com criação de versão: o resultado fica **inteiro** em uma das duas versões, nunca misto.

## 5. Contrato, regras e códigos de erro

Operações 10 e 11 (T215); ajuste 20; regra 11 do planejamento; código novo `VERSAO_SEM_ALTERACAO`.

## 6. Testes

Serviço: criação, cópia, vigente, registro novo na vigente, correção na versão antiga, edição de versão anterior impossível, versão sem alteração. Concorrência: T218.

## 7. Critérios de aceite

- [ ] A nova versão nasce da vigente, com as validações da T201.
- [ ] Registro novo usa a vigente; correção usa a versão do resultado.
- [ ] Versão anterior não é editável; criação simultânea é tratada.

## 8. Cuidados e fora de escopo

- Não revalidar nem migrar resultados antigos para a versão nova.
- Registrar `VERSAO_SEM_ALTERACAO` nas convenções ao implementar.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF30** (interface Web; requisitos relacionados: RF06, RF14, RF26, RF27): “Permitir criar novas versões das definições de avaliações, preservando a associação dos resultados anteriores à versão utilizada no registro.”

### 9.2 Critério de aceite do PBI (planejamento)

> uma definição já utilizada evolui por nova versão; versões anteriores ficam inalteradas; cada resultado identifica a versão; novos resultados usam a versão vigente; consultas históricas mostram a unidade e os limites da versão original; correções respeitam essa versão.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 11 | RF30: toda definição existente vira a versão 1 e os resultados existentes apontam para ela. Só o pesquisador cria versão, e a anterior não pode ser editada | T213 a T217 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T214 · Criação de versão e versão vigente.** Primeiro implemente a criação de nova versão a partir da vigente, com as validações da T201. Depois faça o registro novo usar a versão vigente no momento, e a correção usar a versão do resultado. Em seguida impeça editar versão anterior. Por fim, trate a criação simultânea de versões.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
