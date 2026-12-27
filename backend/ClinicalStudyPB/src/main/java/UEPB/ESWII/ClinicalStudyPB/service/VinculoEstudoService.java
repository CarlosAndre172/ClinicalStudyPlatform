package UEPB.ESWII.ClinicalStudyPB.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoResponse;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Estudo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Usuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VinculoEstudo;
import UEPB.ESWII.ClinicalStudyPB.repository.EstudoRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.UsuarioRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.VinculoEstudoRepository;

/**
 * Gestão dos vínculos de pesquisador pelo administrador (RF31, T174; seção 5 das convenções da Sprint 5). O vínculo
 * PARTICIPANTE nasce e permanece com a conta do participante ({@link VinculoContaService}) e não é gerido aqui.
 */
@Service
@Transactional
public class VinculoEstudoService {

    public static final String VINCULO_DUPLICADO = "VINCULO_DUPLICADO";
    public static final String PAPEL_CONFLITANTE_NO_ESTUDO = "PAPEL_CONFLITANTE_NO_ESTUDO";
    public static final String CONTA_INATIVA = "CONTA_INATIVA";
    public static final String PERFIL_INCOMPATIVEL_COM_O_PAPEL = "PERFIL_INCOMPATIVEL_COM_O_PAPEL";
    public static final String PAPEL_NAO_GERENCIAVEL = "PAPEL_NAO_GERENCIAVEL";
    public static final String ULTIMO_PESQUISADOR_DO_ESTUDO = "ULTIMO_PESQUISADOR_DO_ESTUDO";

    private final VinculoEstudoRepository vinculos;
    private final UsuarioRepository usuarios;
    private final EstudoRepository estudos;
    private final Clock clock;

    public VinculoEstudoService(VinculoEstudoRepository vinculos, UsuarioRepository usuarios, EstudoRepository estudos,
            Clock clock) {
        this.vinculos = vinculos;
        this.usuarios = usuarios;
        this.estudos = estudos;
        this.clock = clock;
    }

    /** Vínculos da conta, por papel e título do estudo (tela de Usuários). 404 se a conta não existe. */
    @Transactional(readOnly = true)
    public List<VinculoResponse> daConta(UUID usuarioId) {
        if (!usuarios.existsById(usuarioId)) {
            throw contaNaoEncontrada(usuarioId);
        }
        return vinculos.findByUsuarioId(usuarioId).stream().map(v -> VinculoResponse.de(v, clock, true)).toList();
    }

    /** Vínculos do estudo, por papel e nome (aba Resumo), sem o e-mail dos participantes. */
    @Transactional(readOnly = true)
    public List<VinculoResponse> doEstudo(UUID estudoId) {
        if (!estudos.existsById(estudoId)) {
            throw new RecursoNaoEncontradoException("Estudo não encontrado: " + estudoId);
        }
        return vinculos.findByEstudoId(estudoId).stream().map(v -> VinculoResponse.de(v, clock, false)).toList();
    }

    /**
     * Cria o vínculo PESQUISADOR (RQ-T174-02). Ordem: conta e estudo (404) → papel gerenciável → perfil → conta ativa
     * → vínculo existente no estudo (mesmo papel: duplicado; outro: conflitante).
     */
    public VinculoResponse criar(UUID usuarioId, VinculoRequest dados, UUID criadoPorId) {
        Usuario conta = usuarios.findById(usuarioId).orElseThrow(() -> contaNaoEncontrada(usuarioId));
        Estudo estudo = estudos.findById(dados.estudoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estudo não encontrado: " + dados.estudoId()));
        if (dados.papel() != PapelVinculo.PESQUISADOR) {
            throw new ConflitoRegraException(PAPEL_NAO_GERENCIAVEL,
                    "O vínculo de participante nasce da conta do participante, feita pela coordenação");
        }
        if (conta.getPerfil() != PerfilUsuario.PESQUISADOR) {
            throw new ConflitoRegraException(PERFIL_INCOMPATIVEL_COM_O_PAPEL,
                    "Só uma conta de perfil pesquisador pode ser pesquisadora de um estudo");
        }
        if (!conta.isAtivo()) {
            throw new ConflitoRegraException(CONTA_INATIVA, "A conta informada está desativada");
        }
        var papelAtual = vinculos.papelDe(usuarioId, estudo.getId());
        if (papelAtual.isPresent()) {
            throw papelAtual.get() == dados.papel() ? duplicado() : conflitante();
        }
        Usuario autor = criadoPorId == null ? null : usuarios.findById(criadoPorId).orElse(null);
        VinculoEstudo salvo;
        try {
            salvo = vinculos.saveAndFlush(new VinculoEstudo(conta, estudo, PapelVinculo.PESQUISADOR, autor));
        } catch (DataIntegrityViolationException corrida) {
            // outra requisição criou o vínculo entre a checagem e o INSERT: o UNIQUE é a última defesa
            throw duplicado();
        }
        return VinculoResponse.de(salvo, clock, true);
    }

    /**
     * Remove um vínculo PESQUISADOR (RQ-T174-03). O estudo é bloqueado antes de contar os pesquisadores, para duas
     * remoções simultâneas não deixarem o estudo sem nenhum.
     */
    public void remover(UUID vinculoId) {
        UUID estudoId = vinculos.estudoDoVinculo(vinculoId).orElseThrow(() -> vinculoNaoEncontrado(vinculoId));
        estudos.buscarComBloqueio(estudoId).orElseThrow(() -> vinculoNaoEncontrado(vinculoId));
        VinculoEstudo vinculo = vinculos.buscarCompleto(vinculoId).orElseThrow(() -> vinculoNaoEncontrado(vinculoId));
        if (vinculo.getPapel() != PapelVinculo.PESQUISADOR) {
            throw new ConflitoRegraException(PAPEL_NAO_GERENCIAVEL,
                    "O vínculo de participante acompanha a participação e não é removido por aqui");
        }
        if (vinculos.countByEstudoIdAndPapel(estudoId, PapelVinculo.PESQUISADOR) <= 1) {
            throw new ConflitoRegraException(ULTIMO_PESQUISADOR_DO_ESTUDO,
                    "Este é o único pesquisador do estudo; vincule outro antes de remover este");
        }
        vinculos.delete(vinculo);
        vinculos.flush();
    }

    static ConflitoRegraException duplicado() {
        return new ConflitoRegraException(VINCULO_DUPLICADO, "A conta já tem vínculo com este estudo");
    }

    static ConflitoRegraException conflitante() {
        return new ConflitoRegraException(PAPEL_CONFLITANTE_NO_ESTUDO,
                "A conta já tem outro papel neste estudo; uma conta tem um único papel por estudo");
    }

    private static RecursoNaoEncontradoException contaNaoEncontrada(UUID id) {
        return new RecursoNaoEncontradoException("Conta não encontrada: " + id);
    }

    private static RecursoNaoEncontradoException vinculoNaoEncontrado(UUID id) {
        return new RecursoNaoEncontradoException("Vínculo não encontrado: " + id);
    }
}
