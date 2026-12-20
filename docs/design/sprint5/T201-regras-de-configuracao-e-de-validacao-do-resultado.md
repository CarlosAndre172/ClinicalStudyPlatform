# T201 · Regras de configuração e de validação do resultado

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 5h · **Prazo:** Sex 15/01  
> **Depende de:** T200  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Implementar as regras da configuração e da validação do resultado: mínimo menor ou igual ao máximo, campos obrigatórios, bloqueio de alteração com resultado existente (409 `DEFINICAO_JA_UTILIZADA`), valor numérico exato com até 2 casas e dentro dos limites (limites inclusivos), rejeição de envio vazio de avaliação obrigatória (400 `CAMPO_OBRIGATORIO`) e conversão de vírgula na tela.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `ResultadoAtividadeService.registrar` (Sprint 3) valida por categoria (`AVALIACAO_CLINICA` exige `valor`, `unidade`) e grava `valor` como `String`; erros existentes: `VALOR_OBRIGATORIO`, `VISITA_NAO_REALIZADA`, `ESTUDO_ENCERRADO`, `PARTICIPANTE_RETIRADO`.
- O valor numérico é guardado como **texto canônico** (ajuste 18): ponto decimal e 2 casas só quando existirem (`"118"`, `"36.5"`); o servidor aceita só ponto e a tela converte a vírgula.
- As regras puras ficam em `domain/regra` (`RegraDefinicaoAvaliacao`, `RegraValorNumerico`) e são reusadas pela correção (T207) e pelas versões (T214).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/regra/RegraDefinicaoAvaliacao.java` | Criar | Validação da configuração |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/regra/RegraValorNumerico.java` | Criar | Validação do valor pelo tipo e limites |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/DefinicaoAvaliacaoService.java` | Alterar | Aplica a regra e o bloqueio |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ResultadoAtividadeService.java` | Alterar | Valida pela definição |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ResultadoRequest.java` | Alterar | Valor opcional no tipo; vazio tratado no serviço |
| `web/ClinicalStudyPB/src/utils/numero.ts` | Criar | Converte vírgula em ponto antes do envio |
| `web/ClinicalStudyPB/src/api/avaliacoes.ts` | Alterar | Mapeamento dos erros novos |
| `web/ClinicalStudyPB/src/api/erros.ts` | Alterar | Mensagens por código |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RegraValorNumericoTest.java` | Criar | Tabela de limites |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/RegraDefinicaoAvaliacaoTest.java` | Criar | Configuração |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T201-NN`) precisam estar atendidos para a task ser concluída.

### Configuração
- **RQ-T201-01** `mínimo <= máximo` quando ambos informados (igual é válido): violação → 400 `MINIMO_MAIOR_QUE_MAXIMO`; limites são opcionais (um só ou nenhum).
- **RQ-T201-02** `NUMERICA` exige **unidade** não vazia (1 a 20 caracteres, sem espaços nas pontas) → 400 `UNIDADE_OBRIGATORIA`; `TEXTO` não aceita limites (400 `VALIDACAO_CAMPOS`).
- **RQ-T201-03** Tipo `NUMERICA` em atividade que não é `AVALIACAO_CLINICA` → 409 `DEFINICAO_NUMERICA_SO_PARA_AVALIACAO` (regra 9); definição `TEXTO` de atividade de outra categoria é aceita e ignorada.
- **RQ-T201-04** Limites com até 2 casas decimais e no máximo 10 dígitos inteiros; mais que isso → 400 `VALIDACAO_CAMPOS`.

### Bloqueio com resultado
- **RQ-T201-05** Se já existe **qualquer resultado** para a atividade, alterar tipo, unidade, obrigatoriedade ou limites → 409 `DEFINICAO_JA_UTILIZADA` ("já há resultados gravados; crie uma nova versão"). Regravar a **mesma** definição é permitido (idempotência).
- **RQ-T201-06** A verificação ocorre sob bloqueio da definição (`PESSIMISTIC_WRITE`), para a gravação concorrente com o primeiro resultado ser serializada.
- **RQ-T201-07** A partir da T214 o bloqueio vira "crie nova versão"; o código `DEFINICAO_JA_UTILIZADA` continua para o `PUT` direto.

### Valor do resultado
- **RQ-T201-08** Para definição `NUMERICA`: o valor tem de ser número decimal com **ponto** → senão 400 `VALOR_NAO_NUMERICO`; **no máximo 2 casas** → 400 `CASAS_DECIMAIS_EXCEDIDAS`; dentro de `[mínimo, máximo]` **com os próprios limites aceitos** → senão 400 `VALOR_FORA_DOS_LIMITES`. Comparação sempre em `BigDecimal` (`compareTo`), nunca em `double`.
- **RQ-T201-09** Aceitar espaços nas pontas e zeros à esquerda; guardar o texto canônico (sem zeros à esquerda, sem zeros à direita desnecessários). Notação científica, "NaN", "Infinity" e separador de milhar são `VALOR_NAO_NUMERICO`.
- **RQ-T201-10** Para `TEXTO`: as regras da Sprint 3 continuam (obrigatório não vazio, tamanho máximo).

### Obrigatoriedade
- **RQ-T201-11** Definição obrigatória com valor ausente, vazio ou só espaços → 400 `CAMPO_OBRIGATORIO`; **apagar** (enviar vazio sobre) um valor obrigatório já gravado → o mesmo 400 e o valor antigo permanece.
- **RQ-T201-12** Definição **não** obrigatória: vazio continua sendo 400 `VALOR_OBRIGATORIO` na Sprint 3 (o campo ou tem valor ou não é enviado); não mudar.

### Mensagens e tela
- **RQ-T201-13** As mensagens trazem o que faltou: "O valor deve estar entre 60 e 200 mmHg" (com o intervalo e a unidade), "Informe o valor de Pressão sistólica", "Use no máximo 2 casas decimais".
- **RQ-T201-14** Na tela, `utils/numero.ts` converte `"36,5"` em `"36.5"` **antes do envio**; o servidor continua recusando vírgula.

## 5. Contrato, regras e códigos de erro

Seção 5 das convenções (códigos e ordem "Definição e resultado"); ajuste 18; regra 9 do planejamento.

## 6. Testes

Tabela de valores de `RegraValorNumerico`: igual ao mínimo, igual ao máximo, logo abaixo (59.99) e logo acima (200.01), 3 casas, vírgula, texto, vazio, notação científica; serviço e endpoint na T204.

## 7. Critérios de aceite

- [ ] Mínimo maior que máximo, unidade ausente e alteração com resultado são recusados com os códigos do contrato.
- [ ] Valor numérico validado em decimal exato, com limites inclusivos e até 2 casas.
- [ ] Envio vazio de avaliação obrigatória e apagamento de valor obrigatório são recusados na API.

## 8. Cuidados e fora de escopo

- Nada de `double`: 0.1 + 0.2 e o limite 60.00 quebram comparações.
- A conversão da vírgula é só da tela; a API é estrita.
- Não migrar valores antigos para o formato canônico: ficam como estão e só são validados quando corrigidos.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF26** (interface Web; requisitos relacionados: RF06, RF14): “Permitir configurar avaliações numéricas com unidade de medida, obrigatoriedade e limites mínimo e máximo, validando os resultados informados.”

### 9.2 Critério de aceite do PBI (planejamento)

> a configuração impede mínimo maior que máximo; campos obrigatórios são preenchidos; valores fora dos limites são recusados com mensagem clara; valores iguais aos limites são aceitos; resultados existentes continuam consultáveis; definições com resultados não são alteradas diretamente.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 9 | RF26: a configuração numérica vale para atividades da categoria avaliação clínica; as demais continuam textuais. Aceita até 2 casas decimais. Os campos obrigatórios precisam ser preenchidos: a API recusa gravar avaliação obrigatória vazia, e a visita com obrigatória sem resultado fica marcada como incompleta até o preenchimento. O desfecho continua podendo ser registrado | T199 a T203 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T201 · Regras de configuração e de validação do resultado.** Primeiro escreva as regras de configuração: mínimo menor ou igual ao máximo, campos obrigatórios e bloqueio de alteração quando já há resultado (409 DEFINICAO_JA_UTILIZADA). Depois valide o valor informado: número, até 2 casas, dentro dos limites, com os próprios limites aceitos, usando tipo decimal exato. Em seguida recuse na API o envio vazio de avaliação obrigatória (400 CAMPO_OBRIGATORIO) e o apagamento de um valor obrigatório já gravado. Depois aceite vírgula ou ponto na tela, convertendo antes do envio. Por fim, devolva mensagens claras, com o intervalo permitido ou o campo que falta.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
