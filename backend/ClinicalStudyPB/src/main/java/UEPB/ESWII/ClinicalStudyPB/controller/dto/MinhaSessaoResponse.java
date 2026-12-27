package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.util.List;
import java.util.UUID;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code GET /api/auth/me} (RF31, T175): os campos de {@link UsuarioResponse} mais os vínculos. Sem senha. */
@Schema(description = "Conta autenticada com os vínculos por estudo")
public record MinhaSessaoResponse(
        @Schema(example = "22222222-2222-4222-8222-222222222222") UUID id,
        @Schema(example = "Helena Costa") String nome,
        @Schema(example = "helena.costa@example.com") String email,
        @Schema(example = "PESQUISADOR") PerfilUsuario perfil,
        @Schema(example = "true") boolean ativo,
        @Schema(description = "Vínculos por estudo, por título; vazio para administrador e coordenador")
        List<VinculoDaSessao> vinculos) {

    public static MinhaSessaoResponse de(Usuario usuario, List<VinculoDaSessao> vinculos) {
        return new MinhaSessaoResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPerfil(),
                usuario.isAtivo(), vinculos);
    }
}
