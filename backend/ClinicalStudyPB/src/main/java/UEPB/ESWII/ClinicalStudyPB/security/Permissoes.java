package UEPB.ESWII.ClinicalStudyPB.security;

/**
 * Expressões de autorização (@PreAuthorize) do módulo de recrutamento, conforme a matriz RBAC:
 * o pesquisador escreve critérios e visitas (RF05, RF06); o coordenador escreve candidatos,
 * avaliação, consentimento e inclusão (RF08 a RF11); ambos leem; o administrador não acessa.
 *
 * <p>Sprint 3: só o pesquisador registra e edita os resultados fictícios das avaliações (RF14, regra 4); o
 * coordenador apenas consulta.</p>
 */
public final class Permissoes {

    public static final String LEITURA = "hasAnyRole('PESQUISADOR', 'COORDENADOR')";
    public static final String ESCRITA_PLANEJAMENTO = "hasRole('PESQUISADOR')";
    public static final String ESCRITA_RECRUTAMENTO = "hasRole('COORDENADOR')";
    /** Mesma expressão de {@link #ESCRITA_PLANEJAMENTO}; o nome diz que é a escrita dos resultados (T90). */
    public static final String ESCRITA_RESULTADOS = "hasRole('PESQUISADOR')";
    /**
     * Endpoints do app do participante ({@code /api/me/**}, T109). Desde a T172 (RF31, ajuste 6) também valem para a
     * conta de outro perfil que tem vínculo PARTICIPANTE em algum estudo; o vínculo é consultado no banco.
     */
    public static final String PARTICIPANTE = "hasRole('PARTICIPANTE') or @autorizacaoPorEstudo.temVinculoDeParticipante()";
    /** Aprovar ou recusar pedido de reagendamento (PBI-35, T185); o vínculo no estudo é a camada 2. */
    public static final String DECISAO_REAGENDAMENTO = "hasRole('PESQUISADOR')";
    /** Gestão de usuários e de vínculos (T174). */
    public static final String ADMINISTRACAO = "hasRole('ADMINISTRADOR')";

    private Permissoes() {
    }
}
