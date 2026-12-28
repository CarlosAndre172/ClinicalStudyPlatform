package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dados de uma visita planejada do protocolo (RF06, RF23).
 * A duração é validada pelo serviço para retornar DURACAO_INVALIDA em vez de VALIDACAO_CAMPOS.
 */
@Schema(description = "Payload de cadastro ou edição de uma visita planejada")
public record VisitaRequest(
        @Schema(description = "Nome da visita", example = "Retorno Mensal", maxLength = 100)
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @Schema(description = "Dia alvo da visita, contado a partir da inclusão (dia 0)", example = "30", minimum = "0")
        @NotNull(message = "O dia previsto é obrigatório")
        @Min(value = 0, message = "O dia previsto deve ser maior ou igual a zero")
        Integer diaPrevisto,

        @Schema(description = "Margem em dias, antes e depois do dia previsto (0 a 30)", example = "5", minimum = "0", maximum = "30")
        @NotNull(message = "A tolerância é obrigatória")
        @Min(value = 0, message = "A tolerância deve ser de no mínimo 0 dia")
        @Max(value = 30, message = "A tolerância deve ser de no máximo 30 dias")
        Integer tolerancia,

        @Schema(description = "Duração obrigatória da visita em minutos", example = "60", implementation = Integer.class,
                minimum = "1", maximum = "1440", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer duracaoMinutos) {

    /**
     * Converte a duração do JSON sem truncar valores fracionários ou aceitar estouro de inteiro.
     * Valores não representáveis são tratados pela mesma regra de duração ausente no serviço.
     */
    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public static VisitaRequest doJson(@JsonProperty("nome") String nome,
            @JsonProperty("diaPrevisto") Integer diaPrevisto, @JsonProperty("tolerancia") Integer tolerancia,
            @JsonProperty("duracaoMinutos") BigDecimal duracaoMinutos) {
        Integer duracao = null;
        if (duracaoMinutos != null) {
            try {
                duracao = duracaoMinutos.intValueExact();
            } catch (ArithmeticException ignored) {
                // O serviço devolve DURACAO_INVALIDA para o valor não representável.
            }
        }
        return new VisitaRequest(nome, diaPrevisto, tolerancia, duracao);
    }
}
