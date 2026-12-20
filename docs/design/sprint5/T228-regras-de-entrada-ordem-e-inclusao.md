# T228 · Regras de entrada, ordem e inclusão

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 5h · **Prazo:** Qui 04/02  
> **Depende de:** T227  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Implementar as regras da lista de espera: entrar só com limite atingido, estudo em recrutamento, candidato elegível e consentido; incluir o primeiro da fila verificando de novo as pré-condições do RF11 com o mesmo bloqueio do estudo; impedir a inclusão fora da ordem (inclusive pela inclusão direta); e tratar quem deixou de cumprir as condições (regra 12).

## 2. Contexto: o que já existe e deve ser reaproveitado

- `ParticipacaoService.incluir` (RF11) bloqueia o estudo (`estudoAcesso.buscarComBloqueio`) e verifica, em ordem: estudo em recrutamento, candidato do estudo, `CANDIDATO_JA_INCLUIDO`, elegibilidade (`CANDIDATO_NAO_ELEGIVEL`), consentimento (`CONSENTIMENTO_AUSENTE`), vagas (`VAGAS_ESGOTADAS`).
- Regra 8 do planejamento: a vaga do retirado continua ocupada, então uma vaga só surge se o limite do estudo aumentar — e a vez é do **primeiro** da lista. Regra 12: candidato que deixou de cumprir as condições sai da vez.
- Ordem de verificação da lista de espera (seção 5): 404 → estado do estudo → `CANDIDATO_JA_NA_LISTA` → `LISTA_ESPERA_SEM_LIMITE_ATINGIDO` → `CANDIDATO_NAO_ELEGIVEL` → `CONSENTIMENTO_AUSENTE`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/domain/regra/RegraListaEspera.java` | Criar | Regras puras (ordem, vez, elegibilidade) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ListaEsperaService.java` | Criar | Entrar, remover, incluir próximo |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ParticipacaoService.java` | Alterar | Inclusão direta respeita a fila; extrai a inclusão comum |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/AvaliacaoService.java` | Alterar | Reavaliação reprovada tira da lista |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/EntradaListaEsperaRepository.java` | Alterar | Primeira ativa; bloqueio |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ParticipacaoResponse.java` | Alterar | `origem` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/ListaEsperaServiceTest.java` | Criar | Regras |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T228-NN`) precisam estar atendidos para a task ser concluída.

### Entrar na lista
- **RQ-T228-01** Só entra quem cumpre **todas**: estudo em `RECRUTAMENTO` (senão 409 `ESTUDO_FORA_DE_RECRUTAMENTO`); candidato do estudo e **ainda não incluído** (`CANDIDATO_JA_INCLUIDO`); sem entrada ativa (409 `CANDIDATO_JA_NA_LISTA`); **limite atingido** — `countByEstudoId >= limite` (com vaga livre, 409 `LISTA_ESPERA_SEM_LIMITE_ATINGIDO`, e o caminho é a inclusão direta); **elegível** (avaliação vigente aprovada, `CANDIDATO_NAO_ELEGIVEL`) e **consentido** (`CONSENTIMENTO_AUSENTE`).
- **RQ-T228-02** Tudo sob o **bloqueio do estudo** (o mesmo `buscarComBloqueio` do RF11), para a entrada não correr contra a inclusão nem contra a mudança de limite.
- **RQ-T228-03** A entrada é gravada `ATIVA`, o candidato vira `EM_ESPERA` e o responsável é a conta autenticada.

### Incluir o primeiro da lista
- **RQ-T228-04** `incluirProximo`: bloqueia o estudo; toma a **primeira entrada ativa** (409 `FILA_VAZIA` se não houver); exige estudo em recrutamento e **vaga livre** (409 `SEM_VAGA_PARA_INCLUIR` com o limite ainda atingido) e **verifica de novo as pré-condições do RF11** (elegibilidade e consentimento atuais) com o mesmo código do `ParticipacaoService` (extrair a inclusão comum — **não duplicar**).
- **RQ-T228-05** Se o primeiro **não cumpre mais** as condições (regra 12): a entrada é encerrada (`REMOVIDA`, motivo `PERDEU_ELEGIBILIDADE` ou `PERDEU_CONSENTIMENTO`), o candidato volta a `ELEGIVEL`/`NAO_ELEGIVEL`/`CADASTRADO` conforme a situação real, e o serviço **passa ao próximo**; quem foi removido da vez é devolvido em `removidosDaVez`.
- **RQ-T228-06** Inclusão feita: `Participacao` criada (origem `LISTA_DE_ESPERA`), entrada `INCLUIDA`, candidato `INCLUIDO`; resposta 201 com a participação e os removidos.

### Ordem da fila
- **RQ-T228-07** Existindo **fila ativa** (ao menos uma entrada `ATIVA`), a inclusão **direta** (`POST .../participantes`) só é aceita para o **primeiro da fila**; qualquer outro candidato, inclusive um que não está na lista, recebe 409 `FORA_DA_ORDEM_DA_FILA`. Incluindo diretamente o primeiro, a entrada dele é encerrada como `INCLUIDA`.
- **RQ-T228-08** A verificação da fila acontece **depois** de `CANDIDATO_JA_INCLUIDO` e **antes** de `VAGAS_ESGOTADAS` na inclusão direta (seção 5); sem fila ativa, o RF11 é idêntico ao da Sprint 3.
- **RQ-T228-09** `ParticipacaoResponse.origem` é `DIRETA` ou `LISTA_DE_ESPERA` (calculado: existe entrada `INCLUIDA` do candidato).

### Quem deixou de cumprir as condições (regra 12)
- **RQ-T228-10** Reavaliação **reprovada** de candidato `EM_ESPERA` encerra a entrada na hora (`REMOVIDA`, `PERDEU_ELEGIBILIDADE`) na mesma transação da avaliação; as posições dos demais se recalculam (a posição é calculada).
- **RQ-T228-11** Estudo que sai de recrutamento (execução, encerramento, cancelamento): as entradas ativas são encerradas (`ESTUDO_ENCERRADO`) e os candidatos voltam a `CONSENTIDO`; na dúvida (código de estado desconhecido) **não** apagar.
- **RQ-T228-12** Remoção pelo coordenador: entrada `REMOVIDA` (`REMOVIDO_PELO_COORDENADOR`), candidato volta a `CONSENTIDO`.

## 5. Contrato, regras e códigos de erro

Códigos da seção 5 (`LISTA_ESPERA_SEM_LIMITE_ATINGIDO`, `CANDIDATO_JA_NA_LISTA`, `FORA_DA_ORDEM_DA_FILA`, `FILA_VAZIA`, `SEM_VAGA_PARA_INCLUIR`); ajuste 22; regras 8 e 12 do planejamento.

## 6. Testes

Serviço: cada pré-condição, ordem, inclusão do primeiro, pulo de quem perdeu a condição, inclusão direta com fila, reavaliação reprovada, estudo que sai de recrutamento. Concorrência e endpoints: T232.

## 7. Critérios de aceite

- [ ] Só entra na lista quem cumpre as condições, com limite atingido.
- [ ] A inclusão do primeiro verifica de novo o RF11 sob o bloqueio do estudo e respeita a ordem, também na inclusão direta.
- [ ] Quem deixou de cumprir as condições sai da vez e é informado.

## 8. Cuidados e fora de escopo

- Não copiar a lógica do RF11: extrair o trecho comum.
- A vaga é decidida no momento da inclusão, nunca reservada na entrada.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF29** (interface Web; requisitos relacionados: RF07, RF08, RF09, RF10, RF11): “Manter uma lista de espera de candidatos elegíveis e com consentimento registrado quando o estudo atingir o limite de vagas.”

### 9.2 Critério de aceite do PBI (planejamento)

> a entrada exige elegibilidade e consentimento; a lista é ordenada pela data de entrada; a inclusão é feita por usuário autorizado, na ordem; antes de incluir, o sistema verifica de novo as pré-condições do RF11; o candidato mantém o cadastro ao mudar de situação.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 8 | RF25 e RF29: a vaga do participante retirado continua ocupada, como na Sprint 3. Assim, uma vaga só surge se o limite do estudo aumentar. Se o PO quiser que a retirada libere a vaga, o RF29 e o painel mudam | T193, T228 |
| 12 | RF29: a entrada na lista exige elegibilidade e consentimento; a inclusão segue a ordem de entrada. Quem deixa de cumprir as pré-condições sai da vez, sem perder o cadastro | T227 a T231 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T228 · Regras de entrada, ordem e inclusão.** Primeiro permita entrar na lista só com o limite atingido, estudo em recrutamento, elegível e consentido. Depois implemente a inclusão do primeiro da lista, verificando de novo as pré-condições do RF11 com o mesmo bloqueio do estudo. Em seguida impeça incluir fora da ordem, inclusive pela inclusão direta quando houver fila. Por fim, trate quem deixou de cumprir as condições (regra 12).

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
