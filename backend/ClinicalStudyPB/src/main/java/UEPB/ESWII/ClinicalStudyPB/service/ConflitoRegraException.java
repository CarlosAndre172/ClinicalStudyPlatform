package UEPB.ESWII.ClinicalStudyPB.service;

import java.util.Map;

/**
 * Violação de uma regra de negócio do recrutamento que o cliente pode explicar ao usuário
 * (HTTP 409). Leva um {@code codigo} estável para a tela traduzir a regra em uma mensagem.
 */
public class ConflitoRegraException extends RuntimeException {

    private final String codigo;
    private final Map<String, Object> detalhes;

    public ConflitoRegraException(String codigo, String mensagem) {
        this(codigo, mensagem, Map.of());
    }

    /**
     * Conflito com informações complementares autorizadas para a resposta da API.
     *
     * @param codigo código da regra
     * @param mensagem mensagem da regra
     * @param detalhes dados complementares que podem ser exibidos ao usuário
     */
    public ConflitoRegraException(String codigo, String mensagem, Map<String, Object> detalhes) {
        super(mensagem);
        this.codigo = codigo;
        this.detalhes = Map.copyOf(detalhes);
    }

    public String getCodigo() {
        return codigo;
    }

    public Map<String, Object> getDetalhes() {
        return detalhes;
    }
}
