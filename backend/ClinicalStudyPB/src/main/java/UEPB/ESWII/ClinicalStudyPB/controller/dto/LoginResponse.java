package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.util.List;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resposta do login. RF31 (T175): traz também o perfil global e os vínculos por estudo, para a web e o app decidirem
 * menus, abas e a própria entrada sem outra chamada.
 */
@Schema(description = "Resposta de autenticação com Bearer Token JWT, perfil global e vínculos por estudo")
public record LoginResponse(
        @Schema(description = "Token de autenticação JWT assinado", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String token,

        @Schema(description = "Tipo do token", example = "Bearer")
        String tipo,

        @Schema(description = "Perfil global da conta", example = "PESQUISADOR")
        PerfilUsuario perfil,

        @Schema(description = "Vínculos da conta por estudo, por título; vazio para administrador e coordenador")
        List<VinculoDaSessao> vinculos
) {
    public LoginResponse(String token, PerfilUsuario perfil, List<VinculoDaSessao> vinculos) {
        this(token, "Bearer", perfil, vinculos);
    }
}
