# T203 · Registro de resultados com a definição

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 4h · **Prazo:** Seg 18/01  
> **Depende de:** T201  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Fazer o registro de resultados usar a definição: a aba Avaliações mostra unidade, intervalo e selo obrigatória, usa campo numérico ou de texto conforme o tipo, impede salvar obrigatório em branco, e a API informa se a visita está completa, com o selo e a lista das obrigatórias pendentes na agenda e na aba (regra 9).

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AbaAvaliacoesVisita.tsx` lista as atividades da visita com resultado (`GET /api/visitas-agendadas/{id}/resultados`); `AtividadeComResultadoResponse` e `ResultadosDaVisitaResponse` descrevem a lista; a agenda usa `AgendaItemResponse` e `SelosDaVisita`.
- Regra 9 do planejamento: visita sem todas as avaliações obrigatórias é **incompleta** (informativo), sem impedir o desfecho `REALIZADA`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/AtividadeComResultadoResponse.java` | Alterar | `definicao` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/ResultadosDaVisitaResponse.java` | Alterar | `completa`, `obrigatoriasPendentes` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/AgendaItemResponse.java` | Alterar | `avaliacaoIncompleta`, `obrigatoriasPendentes` |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/dto/VisitaAgendadaResponse.java` | Alterar | Mesmos campos |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/ResultadoAtividadeService.java` | Alterar | Cálculo de completude |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/SelosDaVisita.java` | Alterar | Selo "Avaliação incompleta" |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAvaliacoesVisita.tsx` | Alterar | Campo por tipo, unidade, intervalo, selo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAgenda.tsx` | Alterar | Selo e lista de pendentes |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/VisitaAgendadaPage.tsx` | Alterar | Selo no cabeçalho |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/SeloAvaliacaoIncompleta.tsx` | Criar | Selo |
| `web/ClinicalStudyPB/src/api/visitasAgendadas.ts` | Alterar | Tipos novos |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T203-NN`) precisam estar atendidos para a task ser concluída.

### Aba Avaliações
- **RQ-T203-01** Cada atividade `AVALIACAO_CLINICA` mostra: unidade, intervalo permitido ("60 a 200 mmHg", ou "mín. 60", "máx. 200", ou nada) e o selo **Obrigatória**.
- **RQ-T203-02** Definição `NUMERICA`: `input` com `inputMode="decimal"`, aceitando vírgula e ponto (convertendo antes de enviar); definição `TEXTO` ou sem definição: campo de texto como hoje.
- **RQ-T203-03** Impedir salvar obrigatório em branco, com o erro **no próprio campo** (cliente) e tratamento de `CAMPO_OBRIGATORIO`, `VALOR_NAO_NUMERICO`, `CASAS_DECIMAIS_EXCEDIDAS` e `VALOR_FORA_DOS_LIMITES` vindos da API.
- **RQ-T203-04** Resultados antigos (sem definição ou com texto livre) continuam sendo **exibidos**, mesmo que não obedeçam à definição atual.

### Completude (API)
- **RQ-T203-05** `completa` é verdadeira quando **todas** as atividades `AVALIACAO_CLINICA` obrigatórias da visita prevista têm resultado; `obrigatoriasPendentes` lista `{acaoId, nome}` das que faltam (vazia quando completa).
- **RQ-T203-06** Só faz sentido para visita `REALIZADA`: para visita não realizada `completa` é `null`/ausente e a agenda não mostra o selo. Visita sem avaliação obrigatória é sempre completa.
- **RQ-T203-07** `AgendaItemResponse` e `VisitaAgendadaResponse` trazem `avaliacaoIncompleta` (boolean) e `obrigatoriasPendentes` (nomes), calculados em **uma consulta agregada** (sem N+1) para a agenda do período.
- **RQ-T203-08** **Não impede** registrar o desfecho `REALIZADA` nem muda a situação da visita (regra 9).

### Selo e lista
- **RQ-T203-09** Selo **"Avaliação incompleta"** na agenda (linha e detalhe da visita) e no cabeçalho da aba Avaliações, com a lista "Faltam: Pressão sistólica, Frequência cardíaca".
- **RQ-T203-10** O selo desaparece quando a última obrigatória é gravada (a tela recarrega a visita).

## 5. Contrato, regras e códigos de erro

Seção 4.2 das convenções (`completa`, `obrigatoriasPendentes`, `definicao`, `avaliacaoIncompleta`); regra 9 do planejamento.

## 6. Testes

Serviço e endpoint: completa/incompleta, visita sem obrigatórias, visita não realizada, retirada. Componentes: campo por tipo, selo, lista de pendentes, resultado antigo exibido. A matriz de limites é da T204.

## 7. Critérios de aceite

- [ ] A aba mostra unidade, intervalo e selo obrigatória, com campo adequado ao tipo.
- [ ] A API informa visita completa ou incompleta e a agenda e a aba mostram o selo e a lista.
- [ ] Resultados antigos continuam visíveis.

## 8. Cuidados e fora de escopo

- Incompleta é informativo: nunca bloquear o desfecho.
- Evitar N+1 na agenda: uma consulta agregada por período.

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

> **T203 · Registro de resultados com a definição.** Primeiro ajuste a aba Avaliações para mostrar unidade, intervalo e o selo obrigatória. Depois use campo numérico para definições numéricas e o campo de texto para as demais. Em seguida impeça salvar campo obrigatório em branco, com o erro no próprio campo, e faça a API devolver se a visita está completa ou incompleta, mostrando o selo e a lista das obrigatórias que faltam na agenda e na aba Avaliações (regra 9). Por fim, confira que resultados antigos continuam sendo exibidos.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
