# T202 · Tela de configuração da avaliação

> **Sprint 5** · PBI-37 · RF26 Avaliações numéricas com unidade e limites  
> **Responsável:** I6 · **Estimativa:** 3h · **Prazo:** Seg 18/01  
> **Depende de:** T200  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Acrescentar, na atividade de categoria avaliação clínica da aba Visitas do estudo, o formulário de tipo, unidade, obrigatoriedade e limites, bloquear os campos quando já há resultados (explicando o motivo) e mostrar os erros no próprio campo.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `AbaVisitas.tsx` lista as visitas previstas e permite criar e editar atividades (`ModalAcao` equivalente); categorias já escolhidas em `tipos.ts`.
- O endpoint é o `GET`/`PUT .../definicao` (T200) e `emUso` indica se há resultados.
- Só o **pesquisador do estudo** edita; o coordenador vê a configuração sem formulário editável.

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/AbaVisitas.tsx` | Alterar | Entrada para configurar a avaliação |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/FormularioDefinicaoAvaliacao.tsx` | Criar | Tipo, unidade, obrigatória, limites |
| `web/ClinicalStudyPB/src/api/avaliacoes.ts` | Alterar | `obterDefinicao`, `salvarDefinicao` |
| `web/ClinicalStudyPB/src/api/tipos.ts` | Alterar | Tipos da definição |
| `web/ClinicalStudyPB/src/mocks/handlers.ts` | Alterar | Mock da definição |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/abas/FormularioDefinicaoAvaliacao.test.tsx` | Criar | Componente |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T202-NN`) precisam estar atendidos para a task ser concluída.

### Formulário
- **RQ-T202-01** Na atividade com categoria `AVALIACAO_CLINICA`, mostrar a seção **Configuração da avaliação**: tipo (Texto/Numérica), unidade (habilitada só no tipo numérica, com exemplo "mmHg"), "Resultado obrigatório" (caixa) e limites mínimo/máximo (só no tipo numérica, opcionais).
- **RQ-T202-02** Em outras categorias a seção não aparece.
- **RQ-T202-03** Aceitar vírgula ou ponto nos limites e converter antes do envio (`utils/numero.ts`); mostrar o valor com vírgula.
- **RQ-T202-04** Mostrar o resumo ("Numérica · mmHg · de 60 a 200 · obrigatória") no cartão da atividade.

### Bloqueio com resultados
- **RQ-T202-05** Quando `emUso` for verdadeiro, **desabilitar** tipo, unidade, obrigatoriedade e limites, com o texto "Esta avaliação já tem resultados; os campos não podem mudar" (a T216 troca o aviso pela ação **Criar nova versão**).
- **RQ-T202-06** Sem permissão de escrita (coordenador, estudo encerrado): os campos aparecem somente leitura.

### Erros
- **RQ-T202-07** Mapear no campo: `MINIMO_MAIOR_QUE_MAXIMO` (no campo máximo), `UNIDADE_OBRIGATORIA` (no campo unidade), `DEFINICAO_JA_UTILIZADA` (aviso no topo, recarregando `emUso`); `VALIDACAO_CAMPOS` pelo campo indicado.
- **RQ-T202-08** Validar no cliente antes do envio (mínimo maior que máximo, unidade vazia) sem substituir a validação do servidor.

## 5. Contrato, regras e códigos de erro

Operações 7 e 8; códigos `MINIMO_MAIOR_QUE_MAXIMO`, `UNIDADE_OBRIGATORIA`, `DEFINICAO_JA_UTILIZADA`.

## 6. Testes

Componente: tipo numérica habilita unidade e limites, vírgula convertida, erro no campo, campos bloqueados com `emUso`, somente leitura para o coordenador, categoria diferente sem seção.

## 7. Critérios de aceite

- [ ] O pesquisador configura tipo, unidade, obrigatoriedade e limites na atividade de avaliação.
- [ ] Com resultados, os campos ficam bloqueados com explicação.
- [ ] Os erros aparecem no campo.

## 8. Cuidados e fora de escopo

- Não permitir desmarcar o bloqueio no cliente: a regra é do servidor.
- A tela não cria a atividade; só configura.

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

### 9.4 Texto original da task no planejamento

> **T202 · Tela de configuração da avaliação.** Primeiro acrescente, na atividade de categoria avaliação clínica, o formulário de tipo, unidade, obrigatoriedade e limites. Depois bloqueie os campos quando a definição já tiver resultados, explicando o motivo. Por fim, trate os erros no campo.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
