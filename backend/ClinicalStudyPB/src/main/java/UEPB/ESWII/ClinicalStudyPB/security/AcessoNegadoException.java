package UEPB.ESWII.ClinicalStudyPB.security;

/**
 * A conta enxerga o estudo, mas o papel dela nele não permite a operação (RF31, T172). Vira 403
 * {@code ACESSO_NEGADO} no {@code ApiExceptionHandler}, no mesmo formato da camada 1.
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
