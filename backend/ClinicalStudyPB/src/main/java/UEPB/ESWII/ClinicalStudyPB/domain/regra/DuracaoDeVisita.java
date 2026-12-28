package UEPB.ESWII.ClinicalStudyPB.domain.regra;

import UEPB.ESWII.ClinicalStudyPB.service.ValidacaoRegraException;

/** RF23 (T178): limites da duração das visitas, em minutos, sem dependências do Spring. */
public final class DuracaoDeVisita {

    public static final int MINIMA = 1;
    public static final int MAXIMA = 1440;
    public static final int PADRAO = 60;

    private DuracaoDeVisita() {
    }

    /**
     * Valida a duração obrigatória da visita.
     *
     * @param duracaoMinutos duração em minutos
     * @throws ValidacaoRegraException se a duração não estiver entre 1 e 1440 minutos
     */
    public static void valida(Integer duracaoMinutos) {
        if (duracaoMinutos == null || duracaoMinutos < MINIMA || duracaoMinutos > MAXIMA) {
            throw new ValidacaoRegraException("DURACAO_INVALIDA",
                    "A duração da visita deve ser de " + MINIMA + " a " + MAXIMA + " minutos.");
        }
    }
}
