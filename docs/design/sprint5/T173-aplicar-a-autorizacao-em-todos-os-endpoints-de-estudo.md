# T173 · Aplicar a autorização em todos os endpoints de estudo

> **Sprint 5** · PBI-33 · RF31 Vínculos e permissões por estudo  
> **Responsável:** I4 · **Estimativa:** 6h · **Prazo:** Sex 18/12  
> **Depende de:** T172  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Aplicar a autorização por estudo em todos os endpoints que recebem estudo ou um filho dele, filtrar as listagens para o que a conta pode ler e conferir que os caminhos `/me` continuam mostrando só as próprias participações.

## 2. Contexto: o que já existe e deve ser reaproveitado

- Controllers com `estudoId` no caminho: `Estudo`, `Criterio`, `Visita`, `Candidato`, `Participacao`, `Agenda`, `EstudoTransicao`, `Solicitacao`, `Painel`, `Relatorio`. Controllers que recebem só o id de um filho: `Avaliacao` e `Consentimento` (candidato), `Agendamento` e `HistoricoParticipante` (participação), `VisitaAgendada` e `ResultadoAtividade` (visita agendada), `Retirada` e `ContaParticipante` (participação), `Solicitacao` (solicitação).
- `EstudoService.listarTodos` e `PainelService.resumoDosEstudos` devolvem todos os estudos; viram listas filtradas.
- `MeController` e os serviços `/me` já filtram por conta (`AcessoParticipante`); aqui só se confere.
- A matriz da T172 é o contrato: cada endpoint cai em uma `Operacao`.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/controller/*.java` | Alterar | Chamar `AutorizacaoPorEstudo.exigir` no início de cada método que recebe estudo ou filho |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/EstudoService.java` | Alterar | `listarTodos` filtrado por `estudosLegiveis()`; criação do estudo cria o vínculo do responsável (ajuste 8) |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/service/PainelService.java` | Alterar | `resumoDosEstudos` filtrado |
| `backend/ClinicalStudyPB/src/main/java/UEPB/ESWII/ClinicalStudyPB/repository/EstudoRepository.java` | Alterar | `findByIdIn` para a listagem filtrada |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/EstudoIntegrationTest.java` | Alterar | Cenários com vínculo |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/support/TokenDeTeste.java` | Alterar | Conta e vínculos nos cenários |
| `backend/ClinicalStudyPB/src/test/java/UEPB/ESWII/ClinicalStudyPB/PermissaoAcessoIntegrationTest.java` | Alterar | Matriz por estudo |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T173-NN`) precisam estar atendidos para a task ser concluída.

### Levantamento
- **RQ-T173-01** Listar, em tabela no Pull Request, **todos** os endpoints de `/api/**` que recebem estudo, participação, candidato, visita, resultado ou solicitação (inclusive agenda, histórico, retirada, painel e relatório), com a `Operacao` de cada um. A lista é a conferência da T176.

### Aplicação
- **RQ-T173-02** Cada endpoint chama `exigir(estudoId, operacao)` na **primeira linha** do método, depois do perfil global (camada 1) e **antes** de qualquer leitura de dado.
- **RQ-T173-03** Endpoints que recebem só o id de um filho resolvem o estudo por `estudoDe...` (uma consulta de projeção) e aplicam o mesmo `exigir`.
- **RQ-T173-04** Escrita de planejamento (critérios, visitas, atividades, transições, edição do estudo) exige `ESCREVER_PLANEJAMENTO`; escrita de recrutamento exige `ESCREVER_RECRUTAMENTO`; resultado exige `ESCREVER_RESULTADOS`.
- **RQ-T173-05** Estudo novo cria o vínculo PESQUISADOR do responsável; trocar o responsável cria o do novo e **mantém** o do antigo (ajuste 8).

### Listagens
- **RQ-T173-06** `GET /api/estudos` devolve só os estudos que a conta pode ler (todos para o coordenador); `GET /api/paineis/estudos` idem.
- **RQ-T173-07** Listagens internas de um estudo (candidatos, participantes, agenda, solicitações) já vêm do estudo autorizado e não precisam de filtro novo.

### Caminhos /me
- **RQ-T173-08** Conferir `/api/me/**` e os serviços do participante: só as participações da própria conta, **inclusive** para a conta de dois papéis (a participação dela no Estudo B, não o que ela pesquisa no A). Registrar o que foi ajustado.

## 5. Contrato, regras e códigos de erro

Matriz da T172 e seção 3 das convenções. Códigos: 403 `ACESSO_NEGADO` e 404 `RECURSO_NAO_ENCONTRADO`; as operações mudam de resposta, não de forma. Registrar as mudanças de comportamento nos YAMLs onde as operações estão descritas (ver a tabela da seção 2 das convenções).

## 6. Testes

Cada endpoint listado ganha pelo menos: (a) pesquisador com vínculo (200); (b) pesquisador sem vínculo (404); (c) papel errado para a operação (403). A bateria completa, com PostgreSQL real, é a T176; aqui os testes que acompanham a mudança de cada controller e a atualização de `PermissaoAcessoIntegrationTest`, `EstudoIntegrationTest` e `TokenDeTeste`.

## 7. Critérios de aceite

- [ ] Nenhum endpoint de estudo fica sem a verificação por vínculo.
- [ ] Listagens trazem só o que a conta pode ler.
- [ ] O participante continua vendo só as próprias participações.

## 8. Cuidados e fora de escopo

- Chamar o componente **antes** de consultar dados: um 404 depois de ler o dado vaza tempo de resposta e mensagem diferentes.
- Não duplicar a regra em cada controller: o controller só diz a operação.
- Os endpoints novos das tasks seguintes já nascem com a verificação (a T172 é o contrato deles).

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF31** (interface Web/Mobile; requisitos relacionados: RF01, RF02, RF03, RF17): “Permitir que uma mesma conta atue como pesquisador em um estudo e participante em outro, com permissões específicas para cada vínculo.”

### 9.2 Critério de aceite do PBI (planejamento)

> a mesma conta é pesquisadora no Estudo A e participante no Estudo B; o papel em um estudo não dá permissão em outro; como participante, a pessoa vê só os próprios dados; as restrições valem na API; a mesma credencial entra na web e no app; contas e vínculos existentes são preservados.

### 9.3 Regras de negócio do planejamento que afetam esta task

| # | Regra proposta | Tasks afetadas |
|---|---|---|
| 1 | RF31: o papel passa a ser por estudo (vínculo conta + estudo + papel: PESQUISADOR ou PARTICIPANTE). ADMINISTRADOR e COORDENADOR continuam perfis globais da conta. Uma conta não tem os dois papéis no mesmo estudo. O administrador cria o vínculo de pesquisador; o coordenador continua vinculando a conta ao participante | T171 a T177 |
| 13 | Erros seguem o formato único (400, 403, 404 e 409, com o código da regra). As migrations usam as faixas V8_33_* a V8_41_*, uma por PBI, acima das faixas V7 da Sprint 4 | Todas as de backend |

### 9.4 Texto original da task no planejamento

> **T173 · Aplicar a autorização em todos os endpoints de estudo.** Primeiro liste todos os endpoints que recebem estudo, participação, visita, resultado ou solicitação (critérios, visitas, estados, agenda, desfechos, resultados, histórico, retirada, solicitações, painel e relatório). Depois aplique o componente da T172 em cada um, inclusive nos que recebem só o id de um filho, resolvendo o estudo pelo relacionamento. Em seguida filtre as listagens (estudos e visão geral) para trazer apenas o que a pessoa pode ler. Por fim, confira os caminhos /me para o participante continuar vendo só as próprias participações.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
