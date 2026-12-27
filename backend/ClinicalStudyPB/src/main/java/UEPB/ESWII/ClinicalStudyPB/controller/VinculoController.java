package UEPB.ESWII.ClinicalStudyPB.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoResponse;
import UEPB.ESWII.ClinicalStudyPB.security.AutorizacaoPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.security.Operacao;
import UEPB.ESWII.ClinicalStudyPB.security.Permissoes;
import UEPB.ESWII.ClinicalStudyPB.service.VinculoEstudoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** RF31 (T174): vínculos por estudo. O administrador gere os de pesquisador; quem lê o estudo vê os do estudo. */
@RestController
@Tag(name = "Vínculos por estudo", description = "RF31 — papel de cada conta em cada estudo")
public class VinculoController {

    private final VinculoEstudoService vinculoService;
    private final AutorizacaoPorEstudo autorizacao;

    public VinculoController(VinculoEstudoService vinculoService, AutorizacaoPorEstudo autorizacao) {
        this.vinculoService = vinculoService;
        this.autorizacao = autorizacao;
    }

    @GetMapping("/api/usuarios/{usuarioId}/vinculos")
    @PreAuthorize(Permissoes.ADMINISTRACAO)
    @Operation(summary = "Vínculos da conta", description = "Ordenados por papel e título do estudo. Só administrador.")
    public List<VinculoResponse> daConta(@PathVariable UUID usuarioId) {
        return vinculoService.daConta(usuarioId);
    }

    @PostMapping("/api/usuarios/{usuarioId}/vinculos")
    @PreAuthorize(Permissoes.ADMINISTRACAO)
    @Operation(summary = "Vincular a conta como pesquisadora de um estudo",
            description = "Só PESQUISADOR. Erros 409: PAPEL_NAO_GERENCIAVEL, PERFIL_INCOMPATIVEL_COM_O_PAPEL, "
                    + "CONTA_INATIVA, VINCULO_DUPLICADO, PAPEL_CONFLITANTE_NO_ESTUDO.")
    public ResponseEntity<VinculoResponse> criar(@PathVariable UUID usuarioId, @Valid @RequestBody VinculoRequest dados,
            @AuthenticationPrincipal Jwt jwt) {
        VinculoResponse criado = vinculoService.criar(usuarioId, dados, Autenticacao.idDe(jwt));
        URI local = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/vinculos/{id}")
                .buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(local).body(criado);
    }

    @DeleteMapping("/api/vinculos/{vinculoId}")
    @PreAuthorize(Permissoes.ADMINISTRACAO)
    @Operation(summary = "Remover vínculo de pesquisador",
            description = "Erros 409: PAPEL_NAO_GERENCIAVEL (vínculo de participante), ULTIMO_PESQUISADOR_DO_ESTUDO.")
    public ResponseEntity<Void> remover(@PathVariable UUID vinculoId) {
        vinculoService.remover(vinculoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/estudos/{estudoId}/vinculos")
    @PreAuthorize(Permissoes.LEITURA)
    @Operation(summary = "Pesquisadores e participantes vinculados ao estudo",
            description = "Ordenados por papel e nome; o e-mail do participante não é exibido. Coordenador e "
                    + "pesquisador do estudo; sem vínculo, 404.")
    public List<VinculoResponse> doEstudo(@PathVariable UUID estudoId) {
        autorizacao.exigir(estudoId, Operacao.LER);
        return vinculoService.doEstudo(estudoId);
    }
}
