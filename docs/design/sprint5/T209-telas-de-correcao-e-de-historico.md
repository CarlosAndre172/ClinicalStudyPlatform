# T209 · Telas de correção e de histórico

> **Sprint 5** · PBI-38 · RF27 Correção de resultados com histórico  
> **Responsável:** I1 · **Estimativa:** 4h · **Prazo:** Qui 21/01  
> **Depende de:** T208  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Trocar a edição direta do resultado pela ação Corrigir (valor atual, novo valor e justificativa), mostrar o selo corrigido e o histórico em ordem com autor e data, exibir o histórico também na ficha do participante (RF15) e tratar os erros no campo.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AbaAvaliacoesVisita.tsx` edita o resultado direto no campo; `FichaParticipantePage.tsx` mostra o histórico do participante (RF15).
- Endpoints: `PUT .../resultados/{acaoId}` (com `justificativa`) e `GET .../correcoes` (T208).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/AbaAvaliacoesVisita.tsx` | Alterar | Valor atual somente leitura e ação Corrigir |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/DialogoCorrigirResultado.tsx` | Criar | Valor atual, novo valor, justificativa |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/HistoricoCorrecoes.tsx` | Criar | Lista em ordem com autor e data |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/SeloCorrigido.tsx` | Criar | Selo |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/FichaParticipantePage.tsx` | Alterar | Histórico de correções por resultado |
| `web/ClinicalStudyPB/src/api/visitasAgendadas.ts` | Alterar | `corrigirResultado`, `listarCorrecoes` |
| `web/ClinicalStudyPB/src/api/erros.ts` | Alterar | Mensagens de `JUSTIFICATIVA_OBRIGATORIA` |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/acompanhamento/DialogoCorrigirResultado.test.tsx` | Criar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T209-NN`) precisam estar atendidos para a task ser concluída.

### Corrigir
- **RQ-T209-01** Quando o resultado já existe, o campo fica **somente leitura** e aparece a ação **Corrigir** (só para o pesquisador do estudo, visita realizada e estudo não encerrado); sem resultado, o registro continua direto (sem justificativa).
- **RQ-T209-02** O diálogo mostra o **valor atual**, o campo do **novo valor** (com unidade e intervalo, vírgula aceita) e a **justificativa** (5 a 500, contador); "Salvar correção" fica desabilitado sem justificativa válida.
- **RQ-T209-03** Erros no campo: `JUSTIFICATIVA_OBRIGATORIA` na justificativa; erros de valor (T201) no novo valor; `ESTUDO_ENCERRADO`, `PARTICIPANTE_RETIRADO` e `VISITA_NAO_REALIZADA` como aviso no diálogo.

### Selo e histórico
- **RQ-T209-04** Resultado com correção mostra o selo **Corrigido**; "Ver histórico" abre a lista em ordem do mais antigo ao mais recente: valor anterior → novo, justificativa, autor e data/hora.
- **RQ-T209-05** Para resultado alterado antes da implantação sem correção registrada, mostrar "Histórico disponível a partir de {data}" (T206).

### Ficha do participante (RF15)
- **RQ-T209-06** Na ficha, cada resultado corrigido mostra o selo e abre o mesmo histórico; o participante sem correção não mostra nada extra. Coordenador e pesquisador do estudo veem o histórico.

## 5. Contrato, regras e códigos de erro

Operação 9, `PUT` com `justificativa`; códigos `JUSTIFICATIVA_OBRIGATORIA`, `VALOR_FORA_DOS_LIMITES` etc.

## 6. Testes

Componente: Corrigir só com permissão, botão desabilitado sem justificativa, erros no campo, selo, histórico em ordem, ficha com histórico, resultado antigo sem correção.

## 7. Critérios de aceite

- [ ] A edição direta foi trocada por Corrigir com valor atual, novo valor e justificativa.
- [ ] O selo e o histórico (ordem, autor, data) aparecem na aba e na ficha.

## 8. Cuidados e fora de escopo

- Não permitir editar o valor sem passar pelo diálogo.
- O histórico é só leitura.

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

### 9.4 Texto original da task no planejamento

> **T209 · Telas de correção e de histórico.** Primeiro troque a edição direta por Corrigir, com o valor atual, o novo valor e a justificativa. Depois mostre o selo corrigido e o histórico em ordem, com autor e data. Em seguida exiba o histórico também na ficha do participante (RF15). Por fim, trate os erros no campo.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
