package UEPB.ESWII.ClinicalStudyPB.security;

/**
 * Operações da matriz papel × operação (RF31, T172; seção 3.2 das convenções da Sprint 5). Cada endpoint de estudo
 * cai em uma delas (T173); a matriz completa está em {@code docs/sprint5/matriz-de-permissoes.md}.
 */
public enum Operacao {
    /** Consultar o estudo e tudo o que pertence a ele. */
    LER,
    /** Critérios, visitas previstas, atividades, definições de avaliação, transições e edição do estudo. */
    ESCREVER_PLANEJAMENTO,
    /** Candidatos, avaliação, consentimento, inclusão, agendamento, desfecho, retirada e lista de espera. */
    ESCREVER_RECRUTAMENTO,
    /** Resultados das atividades das visitas. */
    ESCREVER_RESULTADOS,
    /** Aprovar ou recusar pedidos de reagendamento (PBI-35). */
    DECIDIR_REAGENDAMENTO
}
