package UEPB.ESWII.ClinicalStudyPB.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.AcaoRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.AcaoResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.ErroResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VisitaRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VisitaResponse;
import UEPB.ESWII.ClinicalStudyPB.security.AutorizacaoPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.security.Operacao;
import UEPB.ESWII.ClinicalStudyPB.security.Permissoes;
import UEPB.ESWII.ClinicalStudyPB.service.VisitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "Visitas planejadas", description = "RF06/RF23 — Visitas do protocolo (dia previsto, tolerância, duração) e suas ações; escrita do pesquisador só com o estudo em planejamento")
public class VisitaController {

    private final VisitaService visitaService;

    private final AutorizacaoPorEstudo autorizacao;

    public VisitaController(VisitaService visitaService, AutorizacaoPorEstudo autorizacao) {
        this.autorizacao = autorizacao;
        this.visitaService = visitaService;
    }

    @GetMapping("/estudos/{estudoId}/visitas")
    @PreAuthorize(Permissoes.LEITURA)
    @Operation(summary = "Listar as visitas do estudo", description = "Visitas ordenadas pelo dia previsto, com a duração e as suas ações.")
    public List<VisitaResponse> listar(@PathVariable UUID estudoId) {
        autorizacao.exigir(estudoId, Operacao.LER);
        return visitaService.listar(estudoId);
    }

    @PostMapping("/estudos/{estudoId}/visitas")
    @PreAuthorize(Permissoes.ESCRITA_PLANEJAMENTO)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar visita planejada",
            description = "Duração obrigatória de 1 a 1440 minutos (400 DURACAO_INVALIDA). "
                    + "Dois dias previstos iguais ou estudo fora de planejamento são recusados (409).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Visita criada.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = VisitaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos, corpo malformado ou duração inválida (DURACAO_INVALIDA).",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Estudo ou visita não encontrado, ou estudo não legível.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "409", description = "ESTUDO_FORA_DE_PLANEJAMENTO ou VISITA_DIA_DUPLICADO.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class)))
    })
    public VisitaResponse criar(@PathVariable UUID estudoId, @Valid @RequestBody VisitaRequest dados) {
        autorizacao.exigir(estudoId, Operacao.ESCREVER_PLANEJAMENTO);
        return visitaService.criar(estudoId, dados);
    }

    @PutMapping("/estudos/{estudoId}/visitas/{id}")
    @PreAuthorize(Permissoes.ESCRITA_PLANEJAMENTO)
    @Operation(summary = "Atualizar visita planejada",
            description = "Duração obrigatória de 1 a 1440 minutos (400 DURACAO_INVALIDA). "
                    + "A edição só é permitida em planejamento (409 ESTUDO_FORA_DE_PLANEJAMENTO).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Visita atualizada.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = VisitaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos, corpo malformado ou duração inválida (DURACAO_INVALIDA).",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Estudo ou visita não encontrado, ou estudo não legível.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "409", description = "ESTUDO_FORA_DE_PLANEJAMENTO ou VISITA_DIA_DUPLICADO.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResponse.class)))
    })
    public VisitaResponse atualizar(@PathVariable UUID estudoId, @PathVariable UUID id,
            @Valid @RequestBody VisitaRequest dados) {
        autorizacao.exigir(estudoId, Operacao.ESCREVER_PLANEJAMENTO);
        return visitaService.atualizar(estudoId, id, dados);
    }

    @DeleteMapping("/estudos/{estudoId}/visitas/{id}")
    @PreAuthorize(Permissoes.ESCRITA_PLANEJAMENTO)
    @Operation(summary = "Excluir visita planejada", description = "Remove também todas as ações da visita.")
    public ResponseEntity<Void> excluir(@PathVariable UUID estudoId, @PathVariable UUID id) {
        autorizacao.exigir(estudoId, Operacao.ESCREVER_PLANEJAMENTO);
        visitaService.excluir(estudoId, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/visitas/{visitaId}/acoes")
    @PreAuthorize(Permissoes.ESCRITA_PLANEJAMENTO)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar ação (procedimento) em uma visita")
    public AcaoResponse criarAcao(@PathVariable UUID visitaId, @Valid @RequestBody AcaoRequest dados) {
        autorizacao.exigir(autorizacao.estudoDaVisitaPrevista(visitaId), Operacao.ESCREVER_PLANEJAMENTO);
        return visitaService.criarAcao(visitaId, dados);
    }

    @PutMapping("/visitas/{visitaId}/acoes/{id}")
    @PreAuthorize(Permissoes.ESCRITA_PLANEJAMENTO)
    @Operation(summary = "Atualizar ação de uma visita")
    public AcaoResponse atualizarAcao(@PathVariable UUID visitaId, @PathVariable UUID id,
            @Valid @RequestBody AcaoRequest dados) {
        autorizacao.exigir(autorizacao.estudoDaVisitaPrevista(visitaId), Operacao.ESCREVER_PLANEJAMENTO);
        return visitaService.atualizarAcao(visitaId, id, dados);
    }

    @DeleteMapping("/visitas/{visitaId}/acoes/{id}")
    @PreAuthorize(Permissoes.ESCRITA_PLANEJAMENTO)
    @Operation(summary = "Excluir ação de uma visita")
    public ResponseEntity<Void> excluirAcao(@PathVariable UUID visitaId, @PathVariable UUID id) {
        autorizacao.exigir(autorizacao.estudoDaVisitaPrevista(visitaId), Operacao.ESCREVER_PLANEJAMENTO);
        visitaService.excluirAcao(visitaId, id);
        return ResponseEntity.noContent().build();
    }
}
