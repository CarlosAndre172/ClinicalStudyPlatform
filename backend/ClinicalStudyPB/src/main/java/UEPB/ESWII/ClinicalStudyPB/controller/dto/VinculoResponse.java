package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VinculoEstudo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Vínculo conta + estudo + papel (RF31, T174). Nunca traz senha nem hash. Na ficha do estudo o e-mail do participante
 * fica nulo (RQ-T174-09): quem pesquisa ou coordena vê só o nome.
 */
@Schema(description = "Vínculo de uma conta com um estudo")
public record VinculoResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID usuarioId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Pessoa Ípsilon (Ficticia)") String usuarioNome,
        @Schema(nullable = true, example = "demo.doispapeis@clinicalstudy.test") String usuarioEmail,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID estudoId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "Demo - Papéis por estudo A") String estudoTitulo,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "PESQUISADOR") PapelVinculo papel,
        @Schema(nullable = true, description = "Quem criou; nulo nos vínculos da migração") String criadoPorNome,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) OffsetDateTime criadoEm) {

    public static VinculoResponse de(VinculoEstudo vinculo, Clock clock, boolean comEmailDoParticipante) {
        boolean ocultarEmail = !comEmailDoParticipante && vinculo.getPapel() == PapelVinculo.PARTICIPANTE;
        return new VinculoResponse(vinculo.getId(), vinculo.getUsuario().getId(), vinculo.getUsuario().getNome(),
                ocultarEmail ? null : vinculo.getUsuario().getEmail(), vinculo.getEstudo().getId(),
                vinculo.getEstudo().getTitulo(), vinculo.getPapel(),
                vinculo.getCriadoPor() == null ? null : vinculo.getCriadoPor().getNome(),
                vinculo.getCriadoEm().atZone(clock.getZone()).toOffsetDateTime());
    }
}
