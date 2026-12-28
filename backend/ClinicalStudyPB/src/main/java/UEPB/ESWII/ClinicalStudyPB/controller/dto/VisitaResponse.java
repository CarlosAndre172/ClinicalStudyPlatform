package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.util.List;
import java.util.UUID;

import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaPlanejada;
import io.swagger.v3.oas.annotations.media.Schema;

public record VisitaResponse(
        UUID id,
        UUID estudoId,
        String nome,
        int diaPrevisto,
        int tolerancia,
        @Schema(description = "Duração prevista da visita em minutos", example = "60", implementation = Integer.class,
                minimum = "1", maximum = "1440", requiredMode = Schema.RequiredMode.REQUIRED)
        int duracaoMinutos,
        int ordem,
        List<AcaoResponse> acoes) {

    public static VisitaResponse de(VisitaPlanejada visita) {
        return new VisitaResponse(visita.getId(), visita.getEstudo().getId(), visita.getNome(),
                visita.getDiaPrevisto(), visita.getTolerancia(), visita.getDuracaoMinutos(), visita.getOrdem(),
                visita.getAcoes().stream().map(AcaoResponse::de).toList());
    }
}
