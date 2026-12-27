package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.util.UUID;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VinculoEstudo;
import io.swagger.v3.oas.annotations.media.Schema;

/** Papel da conta em um estudo, devolvido no login e em {@code GET /api/auth/me} (RF31, T175). */
@Schema(description = "Vínculo da conta logada com um estudo")
public record VinculoDaSessao(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID estudoId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Demo - Papéis por estudo B") String estudoTitulo,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "PARTICIPANTE") PapelVinculo papel) {

    public static VinculoDaSessao de(VinculoEstudo vinculo) {
        return new VinculoDaSessao(vinculo.getEstudo().getId(), vinculo.getEstudo().getTitulo(), vinculo.getPapel());
    }
}
