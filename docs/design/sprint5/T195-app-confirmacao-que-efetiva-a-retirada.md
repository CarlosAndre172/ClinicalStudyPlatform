# T195 · App: confirmação que efetiva a retirada

> **Sprint 5** · PBI-36 · RF25 Retirada voluntária efetivada pelo participante  
> **Responsável:** I5 · **Estimativa:** 4h · **Prazo:** Ter 12/01  
> **Depende de:** T193  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Reescrever o texto da tela do app para deixar claro que a confirmação é imediata e irreversível, manter a ciência obrigatória e a confirmação em dois passos, mostrar o estudo como Retirado logo após a resposta, atualizar as listas de visitas e tratar falha de rede sem mostrar a retirada como feita.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `app/estudos/retirada.tsx` (Sprint 4, T139): texto de pedido, caixa de ciência, botão em dois passos, motivo opcional. `api/solicitacoes.ts` chama `POST /api/me/estudos/{id}/pedido-retirada`.
- `app/estudos/[estudoId].tsx` mostra a participação; `(tabs)/estudos.tsx` e `(tabs)/visitas.tsx` listam estudos e visitas.
- A resposta agora é `MinhaRetiradaResponse` (T192).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `mobile/ClinicalStudyPB/src/app/estudos/retirada.tsx` | Alterar | Texto imediato e irreversível; fluxo de dois passos |
| `mobile/ClinicalStudyPB/src/app/estudos/[estudoId].tsx` | Alterar | Estado Retirado e sem botão de retirada |
| `mobile/ClinicalStudyPB/src/api/solicitacoes.ts` | Alterar | Tipo `MinhaRetiradaResponse` |
| `mobile/ClinicalStudyPB/src/api/mocks/` | Alterar | Resposta da retirada |
| `mobile/ClinicalStudyPB/src/utils/solicitacoes.ts` | Alterar | Textos |
| `mobile/ClinicalStudyPB/src/app/(tabs)/visitas.tsx` | Alterar | Recarrega depois da retirada |
| `mobile/ClinicalStudyPB/src/app/(tabs)/estudos.tsx` | Alterar | Recarrega depois da retirada |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T195-NN`) precisam estar atendidos para a task ser concluída.

### Texto e fluxo
- **RQ-T195-01** O título e o texto passam de "Solicitar retirada" para **"Retirar-me do estudo"**, dizendo, em linguagem simples: a retirada vale **agora**, **não pode ser desfeita**, as visitas futuras serão **canceladas**, os pedidos de reagendamento pendentes serão **encerrados**, e o que já foi feito (visitas e resultados) **fica no histórico**.
- **RQ-T195-02** Mantém a **caixa de ciência obrigatória** (o botão fica desabilitado sem ela) e a **confirmação em dois passos** ("Retirar-me" → "Tem certeza? Esta ação não pode ser desfeita" → "Confirmar retirada").
- **RQ-T195-03** O motivo continua **opcional** (0 a 500, com contador); a ausência dele não bloqueia nada.

### Depois da resposta
- **RQ-T195-04** Com o 201, mostrar o estudo como **Retirado** imediatamente (sem esperar nova consulta), com a data da retirada, e remover o botão de retirada.
- **RQ-T195-05** Atualizar as listas: estudos, próximas visitas (as futuras do estudo somem), histórico e pedidos (os de reagendamento encerrados aparecem como recusados com "participante retirado").

### Falhas
- **RQ-T195-06** Falha de rede ou erro de servidor: **não** mostrar a retirada como feita; manter a tela com "Não foi possível confirmar sua retirada. Verifique a conexão e tente de novo".
- **RQ-T195-07** Quando a resposta não chegar (tempo esgotado), consultar `GET /api/me/estudos/{id}` antes de afirmar qualquer coisa: se já estiver `RETIRADO`, mostrar o resultado; se não, mostrar a falha e permitir tentar de novo.
- **RQ-T195-08** 409 `PARTICIPANTE_JA_RETIRADO` mostra o estado Retirado e atualiza as listas; 409 `ESTUDO_ENCERRADO` explica que o estudo já foi encerrado.

## 5. Contrato, regras e códigos de erro

Operação 8 alterada; `MinhaRetiradaResponse`; erros `CIENCIA_OBRIGATORIA`, `ESTUDO_ENCERRADO`, `PARTICIPANTE_JA_RETIRADO`.

## 6. Testes

Jest: texto novo, botão desabilitado sem ciência, dois passos, sucesso mostra Retirado e recarrega listas, falha de rede não mostra retirada, tempo esgotado com consulta posterior, 409. O fluxo Maestro é a T198.

## 7. Critérios de aceite

- [ ] O texto diz que a retirada é imediata e irreversível.
- [ ] O estudo aparece como Retirado logo após a resposta e as listas são atualizadas.
- [ ] Falha de rede nunca mostra a retirada como feita.

## 8. Cuidados e fora de escopo

- Não guardar "retirado" no estado local antes da resposta do servidor.
- Não remover a ciência nem o segundo passo: são as proteções do participante.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF25** (interface Web/Mobile; requisitos relacionados: RF13, RF15, RF16, RF20): “Efetivar a retirada voluntária solicitada pelo participante, registrando a data e cancelando automaticamente suas visitas futuras pendentes.”

### 9.2 Critério de aceite do PBI (planejamento)

> a confirmação efetiva a retirada sem aprovação; a data é automática; visitas futuras pendentes são canceladas; pedidos de reagendamento pendentes são encerrados; novos agendamentos ficam bloqueados; visitas anteriores e resultados continuam no histórico.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 7 | RF25: a confirmação do participante no app efetiva a retirada na hora (hoje o coordenador efetiva). O motivo é opcional. Pedidos de retirada que estiverem pendentes na migração continuam visíveis para o coordenador efetivar | T192 a T196 |

### 9.4 Texto original da task no planejamento

> **T195 · App: confirmação que efetiva a retirada.** Primeiro reescreva o texto da tela para deixar claro que a confirmação é imediata e não pode ser desfeita. Depois mantenha a ciência obrigatória e a confirmação em dois passos. Em seguida mostre o estudo como Retirado logo após a resposta e atualize as listas de visitas. Por fim, trate falha de rede sem mostrar a retirada como feita.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
