# T233 · E2E, demonstração e congelamento de funcionalidades

> **Sprint 5** · PBI-41 · RF29 Lista de espera  
> **Responsável:** I2 · **Estimativa:** 2h · **Prazo:** Qua 10/02  
> **Depende de:** T232  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Escrever o cenário Playwright da lista de espera (estudo lotado, entrada na lista, inclusão na ordem), atualizar a demonstração e as capturas, confirmar que RF23 a RF31 estão na `main`, anunciar o congelamento de funcionalidades e passar o bastão a I1.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Última task de funcionalidade da Sprint 5 (prazo do planejamento: congelamento antes do hardening do PBI-42).
- Convenções (seção 8): estudo "Demo - Lista de espera" (`4101`), `R__demo_41_lista_espera.sql`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/e2e/tests/lista-espera.spec.ts` | Criar | Estudo lotado, entrada e inclusão na ordem |
| `web/ClinicalStudyPB/e2e/pages/ListaEsperaPage.ts` | Criar | Page object |
| `backend/ClinicalStudyPB/src/main/resources/db/demo/R__demo_41_lista_espera.sql` | Criar | Estudo `4101` |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/DemoListaEsperaTest.java` | Criar | Valida a massa |
| `docs/imagens/sprint5/` | Alterar | `rf29-lotado`, `rf29-fila`, `rf29-incluido` |
| `README.md` | Alterar | RF29 |
| `docs/sprint5/congelamento-de-funcionalidades.md` | Criar | Confirmação RF23 a RF31 e regras do congelamento |
| `docs/sprint5/bastao-pbi-41.md` | Criar | Nota para I1 |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T233-NN`) precisam estar atendidos para a task ser concluída.

### E2E
- **RQ-T233-01** Cenário: estudo `4101` com o limite atingido; o coordenador abre um candidato elegível e consentido e vê **Colocar na lista de espera**; coloca três candidatos; a aba mostra a ordem; o pesquisador aumenta o limite em 1; o coordenador tenta incluir o **segundo** diretamente (`FORA_DA_ORDEM_DA_FILA`), usa **Incluir próximo** e o primeiro vira participante; a fila anda.
- **RQ-T233-02** Repetir com `--repeat-each=3`.

### Demonstração e capturas
- **RQ-T233-03** `R__demo_41_lista_espera.sql`: estudo lotado com três candidatos na fila (ids `d8500000-0000-4000-8000-0000000041NN`), idempotente; `DemoListaEsperaTest` confere.
- **RQ-T233-04** Capturas em `docs/imagens/sprint5/`, RF29 no README e marcado como concluído.

### Congelamento de funcionalidades
- **RQ-T233-05** Confirmar, com a lista de Pull Requests e commits, que **RF23 a RF31 estão na `main`** (um item por RF, com o Pull Request); qualquer pendência é registrada e tratada **antes** do anúncio.
- **RQ-T233-06** Anunciar o **congelamento de funcionalidades** (data, hora e canal definidos na reunião): daqui até a Release 3 só entram correções de defeito; mudança de comportamento exige aprovação do PO. Registrar em `docs/sprint5/congelamento-de-funcionalidades.md`.

### Passagem de bastão
- **RQ-T233-07** `docs/sprint5/bastao-pbi-41.md` para **I1** (PBI-42): lista das demonstrações consolidadas (`R__demo_33` … `R__demo_41`), dos E2E novos, das migrations `V8_33_1` a `V8_41_1` para o teste de migração da Release 2 e dos pontos de atenção (concorrência, CHECKs recriados).

## 5. Contrato, regras e códigos de erro

Operações 12 a 15; seção 8 das convenções.

## 6. Testes

`npm run test:e2e -- lista-espera` (`--repeat-each=3`); teste da demonstração; conferência da `main`.

## 7. Critérios de aceite

- [ ] O cenário Playwright cobre estudo lotado, entrada e inclusão na ordem.
- [ ] RF23 a RF31 confirmados na `main`; congelamento anunciado e bastão passado a I1.

## 8. Cuidados e fora de escopo

- Não anunciar o congelamento com Pull Request de funcionalidade ainda aberto.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF29** (interface Web; requisitos relacionados: RF07, RF08, RF09, RF10, RF11): “Manter uma lista de espera de candidatos elegíveis e com consentimento registrado quando o estudo atingir o limite de vagas.”

### 9.2 Critério de aceite do PBI (planejamento)

> a entrada exige elegibilidade e consentimento; a lista é ordenada pela data de entrada; a inclusão é feita por usuário autorizado, na ordem; antes de incluir, o sistema verifica de novo as pré-condições do RF11; o candidato mantém o cadastro ao mudar de situação.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T233 · E2E, demonstração e congelamento de funcionalidades.** Primeiro escreva o cenário Playwright com o estudo lotado, a entrada na lista e a inclusão na ordem. Depois atualize a demonstração e as capturas. Por fim, confirme que RF23 a RF31 estão na main, anuncie o congelamento de funcionalidades e passe o bastão a I1.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
