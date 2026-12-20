# T231 · Aumento de limite e painel

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 2h · **Prazo:** Qua 10/02  
> **Depende de:** T228  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Conferir como o pesquisador aumenta o limite de um estudo em recrutamento e que isso libera a vez do primeiro da lista (regra 8), acrescentar ao painel e ao relatório a quantidade de candidatos em espera e registrar os ajustes.

## 2. Contexto: o que já existe e deve ser reaproveitado

- O limite de participantes é um campo do estudo (`limite_participantes`) editado pelo planejamento do estudo (`EstudoController`, perfil PESQUISADOR do estudo); `EstudoService` valida o mínimo.
- Regra 8: a vaga do retirado continua ocupada; uma vaga só surge se o limite aumentar, e a vez é do primeiro da lista; a inclusão continua sendo decidida pelo coordenador (**não** é automática).
- `PainelService` e `RelatorioService` somam candidatos por situação; a T226 deixou o bastão de `emEspera`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/EstudoService.java` | Conferir | Alteração do limite em recrutamento |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ListaEsperaService.java` | Alterar | Vez do primeiro depois do aumento |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/PainelService.java` | Alterar | `candidatos.emEspera` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/RelatorioService.java` | Alterar | `candidatos.emEspera` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/PainelEstudoResponse.java` | Alterar | Campo |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/RelatorioEstudoResponse.java` | Alterar | Campo |
| `docs/sprint5/indicadores.md` | Alterar | Linha de `emEspera` e a soma dos candidatos |
| `docs/sprint5/lista-de-espera.md` | Criar | Regras e ajustes |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/AumentoDeLimiteListaEsperaTest.java` | Criar | Cenário |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T231-NN`) precisam estar atendidos para a task ser concluída.

### Aumento do limite
- **RQ-T231-01** Conferir por teste: em estudo `RECRUTAMENTO` com limite atingido e fila, o **pesquisador do estudo** aumenta o limite (e o coordenador **não** altera o limite); a partir daí `GET /vagas` mostra vaga livre e **o primeiro da fila** pode ser incluído (`incluir-proximo` 201) ou incluído diretamente.
- **RQ-T231-02** O aumento **não** inclui ninguém sozinho e **não** muda posições; reduzir o limite para abaixo do número de participantes continua recusado como hoje.
- **RQ-T231-03** Com vaga livre e fila, a inclusão direta de **outro** candidato recebe `FORA_DA_ORDEM_DA_FILA` (a vez é do primeiro).
- **RQ-T231-04** Se o conferido exigir ajuste, fazê-lo aqui e registrar.

### Painel e relatório
- **RQ-T231-05** `candidatos.emEspera` entra na **soma dos candidatos** (sétima situação) do painel e do relatório (e nos dois CSV de recrutamento), com o `total` batendo com a soma das sete situações; o filtro de situação **não** o afeta (T220).
- **RQ-T231-06** A tela do painel mostra "Em espera" no funil.

### Registro
- **RQ-T231-07** Registrar em `docs/sprint5/lista-de-espera.md` as regras (quem entra, ordem, vez, perda de condição, estudo que sai do recrutamento) e cada ajuste feito; acrescentar a linha de `emEspera` ao `indicadores.md`.

## 5. Contrato, regras e códigos de erro

Seção 4.2 (`candidatos.emEspera`); regra 8 do planejamento; ajuste 22.

## 6. Testes

`AumentoDeLimiteListaEsperaTest` (aumenta, libera, inclui, ordem); `RelatorioPainelConsistenciaTest` com `emEspera`; soma das sete situações igual ao total.

## 7. Critérios de aceite

- [ ] O aumento do limite libera a vez do primeiro da lista.
- [ ] O painel e o relatório mostram quantos estão em espera.
- [ ] Ajustes registrados.

## 8. Cuidados e fora de escopo

- Nenhuma inclusão automática: sempre decisão do coordenador.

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

> **T231 · Aumento de limite e painel.** Primeiro confira como o pesquisador aumenta o limite de um estudo em recrutamento e que isso libera a vez do primeiro da lista (regra 8). Depois acrescente ao painel a quantidade em espera. Por fim, registre os ajustes.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
