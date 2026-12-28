package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import UEPB.ESWII.ClinicalStudyPB.controller.ApiExceptionHandler;
import UEPB.ESWII.ClinicalStudyPB.service.ConflitoRegraException;

/** T180 (RQ-T180-07): os detalhes são opcionais e o formato anterior do 409 permanece válido. */
class ConflitoRegraExceptionTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    @DisplayName("Conflitos anteriores e conflitos sem leitura não ganham campo detalhes")
    void preservaFormatoSemDetalhes() {
        for (String codigo : List.of("VISITA_JA_AGENDADA", "CONFLITO_DE_HORARIO")) {
            var resposta = handler.tratarConflito(new ConflitoRegraException(codigo, "Conflito"));

            assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(resposta.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
            assertThat(resposta.getBody()).containsExactlyInAnyOrderEntriesOf(Map.of(
                    "status", 409, "codigoRegra", codigo, "mensagem", "Conflito",
                    "errosCampo", List.of(), "erro", "Conflito", "codigo", codigo));
        }
    }

    @Test
    @DisplayName("Conflito com detalhes mantém os campos legados e acrescenta apenas detalhes")
    void incluiDetalhesAutorizados() {
        Map<String, Object> detalhes = Map.of("visitaNome", "Retorno ficticio");
        var resposta = handler.tratarConflito(
                new ConflitoRegraException("CONFLITO_DE_HORARIO", "Conflito", detalhes));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(resposta.getBody()).containsOnlyKeys("status", "codigoRegra", "mensagem", "errosCampo",
                "erro", "codigo", "detalhes")
                .containsEntry("detalhes", detalhes);
    }
}
