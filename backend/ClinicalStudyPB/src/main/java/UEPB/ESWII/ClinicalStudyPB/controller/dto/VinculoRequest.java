package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.util.UUID;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Novo vínculo de uma conta com um estudo (RF31, T174). Só o papel PESQUISADOR é aceito pelo administrador. */
@Schema(description = "Vínculo a criar: estudo e papel (só PESQUISADOR)",
        example = "{\"estudoId\":\"d8500000-0000-4000-8000-000000003301\",\"papel\":\"PESQUISADOR\"}")
public record VinculoRequest(
        @Schema(description = "Estudo do vínculo", example = "d8500000-0000-4000-8000-000000003301",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O estudo é obrigatório") UUID estudoId,
        @Schema(description = "Papel no estudo; o vínculo PARTICIPANTE nasce da conta do participante (coordenador)",
                example = "PESQUISADOR", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O papel é obrigatório") PapelVinculo papel) {
}
