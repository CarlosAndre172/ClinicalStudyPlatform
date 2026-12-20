# T223 · Filtros no painel e no relatório

> **Sprint 5** · PBI-40 · RF28 Painel e relatório com filtros consistentes  
> **Responsável:** I5 · **Estimativa:** 5h · **Prazo:** Ter 02/02  
> **Depende de:** T222  
> **Situação:** ⬜ A implementar

> Antes de começar, leia as [convenções e o contrato compartilhado da Sprint 5](00-convencoes-e-contrato-compartilhado.md): ajustes ao planejamento, endpoints, DTOs, códigos de erro, tabelas e dados de demonstração valem para esta task. A origem dos requisitos está na [seção 9](#9-origem-dos-requisitos-especificação-e-planejamento).

## 1. Objetivo

Criar o componente de filtro de período e situação guardado na URL, levar o filtro do painel ao relatório ao gerá-lo, identificar os participantes retirados nas listas e tabelas e tratar o resultado vazio.

## 2. Contexto: o que já existe e deve ser reaproveitado

- `PainelEstudo.tsx` e `RelatorioPage.tsx` (Sprint 4) já têm seletor de período no relatório; `navegacao.ts` guarda estado de navegação; as abas do estudo usam rotas.
- A API aceita `de`, `ate` e `situacao` (T222).

## 3. Onde implementar

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `web/ClinicalStudyPB/src/componentes/FiltroAcompanhamento.tsx` | Criar | Período e situação |
| `web/ClinicalStudyPB/src/utils/filtroNaUrl.ts` | Criar | Leitura e escrita dos parâmetros na URL |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/painel/PainelEstudo.tsx` | Alterar | Filtro e chamada com parâmetros |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/relatorio/RelatorioPage.tsx` | Alterar | Filtro herdado do painel |
| `web/ClinicalStudyPB/src/api/painel.ts` | Alterar | Parâmetros |
| `web/ClinicalStudyPB/src/api/relatorio.ts` | Alterar | Parâmetros, inclusive nos CSV |
| `web/ClinicalStudyPB/src/componentes/FiltroAcompanhamento.test.tsx` | Criar | Componente |
| `web/ClinicalStudyPB/src/pages/estudos/detalhe/relatorio/RelatorioPage.test.tsx` | Alterar | Retirados e vazio |

## 4. Requisitos a implementar

Todos os requisitos (`RQ-T223-NN`) precisam estar atendidos para a task ser concluída.

### Componente de filtro
- **RQ-T223-01** `FiltroAcompanhamento` com **data inicial**, **data final** (validação "inicial não depois da final" no campo) e **situação** (múltipla escolha com as seis situações e "Todas"), botões **Aplicar** e **Limpar**.
- **RQ-T223-02** O filtro é **guardado na URL** (`?de=2027-01-04&ate=2027-01-31&situacao=REALIZADA&situacao=CANCELADA`): recarregar a página, copiar o link e usar voltar do navegador preservam o filtro; parâmetros inválidos na URL são ignorados com aviso.
- **RQ-T223-03** Acessível: rótulos, foco no primeiro erro, navegação por teclado.

### Do painel ao relatório
- **RQ-T223-04** O botão **Gerar relatório** do painel leva o **mesmo filtro** na URL do relatório; o relatório mostra o filtro aplicado e permite alterá-lo; os botões de CSV baixam já filtrados.

### Retirados e resultado vazio
- **RQ-T223-05** Nas listas e tabelas (visitas do relatório, participantes) os participantes **retirados** são identificados (selo "Retirado" e data) e a legenda explica; as visitas canceladas pela retirada aparecem como canceladas.
- **RQ-T223-06** Resultado **vazio**: mensagem "Nenhum dado para o filtro aplicado" com o filtro e a ação **Limpar filtro**; os números do painel mostram 0 (não "—") e o CSV baixa só com o cabeçalho.

## 5. Contrato, regras e códigos de erro

Parâmetros `de`, `ate`, `situacao` (T222); campos `filtro`, `reagendadas`, `retiradasNoPeriodo`.

## 6. Testes

Componente: URL lida e escrita, período invertido, situação múltipla, painel → relatório com filtro, retirado identificado, resultado vazio.

## 7. Critérios de aceite

- [ ] Filtro de período e situação guardado na URL.
- [ ] O filtro do painel chega ao relatório; retirados identificados; resultado vazio tratado.

## 8. Cuidados e fora de escopo

- Não guardar o filtro em `localStorage`: o link precisa reproduzir a tela.

## 9. Origem dos requisitos (especificação e planejamento)

Texto **sem paráfrase** do planejamento da Sprint 5. Onde ele diverge dos [ajustes da seção 1 das convenções](00-convencoes-e-contrato-compartilhado.md#1-ajustes-em-relação-ao-planejamento-e-por-quê), valem as convenções e este documento.

### 9.1 Requisito do backlog

- **RF28** (interface Web; requisitos relacionados: RF13, RF16, RF21, RF22, RF24, RF25): “Ampliar o painel e o relatório de acompanhamento com filtros por período e situação das visitas, contemplando cancelamentos, reagendamentos e retiradas de participantes.”

### 9.2 Critério de aceite do PBI (planejamento)

> painel e relatório aplicam os mesmos filtros e mostram totais iguais; o período usa a data agendada das visitas e a data da retirada; canceladas aparecem separadas das pendentes; o reagendamento não duplica a visita; participantes retirados são identificados.

### 9.3 Regras de negócio do planejamento que afetam esta task

Nenhuma das 13 regras cita esta task diretamente.

### 9.4 Texto original da task no planejamento

> **T223 · Filtros no painel e no relatório.** Primeiro crie o componente de filtro de período e situação, guardado na URL. Depois leve o filtro do painel para o relatório ao gerar. Em seguida identifique os participantes retirados nas listas e tabelas. Por fim, trate o resultado vazio.

### 9.5 Requisitos que atravessam esta task

- Regra 9.2: “O backend deve disponibilizar uma **API HTTP REST** compartilhada pela web e pelo mobile, documentada no padrão **OpenAPI**”.
- Entregas: “Persistência dos dados, com scripts de criação/migração do banco e dados fictícios para demonstração” e “Tratamento de erros e validações das regras de negócio”.
- Testes (seção 7): “Testes unitários para todas as regras de negócio relevantes”, “Testes de integração para os principais endpoints” e “Execução automatizada dos testes a cada pull request”.
- Regra 9.3: “A interface **web** atende aos perfis de pesquisador, coordenador e administrador.”
- **Definition of Done** (texto completo na [seção 13 das convenções](00-convencoes-e-contrato-compartilhado.md#13-definition-of-done)): critérios de aceite demonstráveis com dados fictícios; dados existentes preservados; regras validadas pela API, além das telas; revisão, CI e Pull Request; testes automatizados e 80% de cobertura do negócio no backend; fluxos anteriores verificados; integração Web/Mobile concluída onde há as duas interfaces; Swagger e YAML atualizados; dados de demonstração, documentação, capturas e nota de bastão no repositório.

---
Parte dos documentos de design da Sprint 5: [índice](README.md) · [convenções e contrato](00-convencoes-e-contrato-compartilhado.md).
