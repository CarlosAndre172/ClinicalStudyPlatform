package UEPB.ESWII.ClinicalStudyPB.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.EstudoRequest;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.StatusEstudo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Estudo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Usuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VinculoEstudo;
import UEPB.ESWII.ClinicalStudyPB.repository.CandidatoRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.EstudoRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.UsuarioRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.VinculoEstudoRepository;
import UEPB.ESWII.ClinicalStudyPB.security.AutorizacaoPorEstudo;

@Service
@Transactional
public class EstudoService {

    private final EstudoRepository estudoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CandidatoRepository candidatoRepository;
    private final VinculoEstudoRepository vinculoRepository;
    private final AutorizacaoPorEstudo autorizacao;

    public EstudoService(EstudoRepository estudoRepository, UsuarioRepository usuarioRepository,
            CandidatoRepository candidatoRepository, VinculoEstudoRepository vinculoRepository,
            AutorizacaoPorEstudo autorizacao) {
        this.estudoRepository = estudoRepository;
        this.usuarioRepository = usuarioRepository;
        this.candidatoRepository = candidatoRepository;
        this.vinculoRepository = vinculoRepository;
        this.autorizacao = autorizacao;
    }

    /** RF31 (T173): só os estudos que a conta lê; o coordenador lê todos ({@code estudosLegiveis()} nulo). */
    @Transactional(readOnly = true)
    public List<Estudo> listarTodos() {
        Set<UUID> legiveis = autorizacao.estudosLegiveis();
        if (legiveis == null) {
            return estudoRepository.findAll();
        }
        return legiveis.isEmpty() ? List.of() : estudoRepository.findByIdIn(legiveis);
    }

    @Transactional(readOnly = true)
    public Estudo buscarPorId(UUID id) {
        return estudoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estudo não encontrado: " + id));
    }

    public Estudo criar(EstudoRequest dados) {
        // RF07: o estado só muda pela máquina de estados (POST /api/estudos/{id}/transicoes)
        if (dados.status() != StatusEstudo.PLANEJAMENTO) {
            throw new ConflitoRegraException("ESTUDO_DEVE_COMECAR_EM_PLANEJAMENTO",
                    "Todo estudo começa em planejamento; use a transição de estado para avançá-lo");
        }
        Estudo estudo = new Estudo();
        preencher(estudo, dados);
        estudo.setStatus(StatusEstudo.PLANEJAMENTO);
        estudo.setId(null);
        Estudo salvo = estudoRepository.save(estudo);
        // RF31 (ajuste 8): o responsável ganha o vínculo PESQUISADOR no estudo novo
        garantirVinculoDoResponsavel(salvo);
        return salvo;
    }

    public Estudo atualizar(UUID id, EstudoRequest dados) {
        // Participa do mesmo bloqueio da transição para não restaurar um estado antigo em um PUT concorrente.
        Estudo estudo = estudoRepository.buscarComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estudo não encontrado: " + id));
        if (dados.status() != estudo.getStatus()) {
            throw new ConflitoRegraException("ESTADO_ALTERADO_FORA_DA_TRANSICAO",
                    "Use o endpoint de transições para alterar o estado do estudo");
        }
        preencher(estudo, dados);
        Estudo salvo = estudoRepository.save(estudo);
        // RF31 (ajuste 8): o novo responsável ganha o vínculo; o do anterior é mantido
        garantirVinculoDoResponsavel(salvo);
        return salvo;
    }

    public void excluir(UUID id) {
        Estudo estudo = buscarPorId(id);
        // A FK candidatos.estudo_id é ON DELETE RESTRICT; sem esta checagem a API responderia 500
        if (candidatoRepository.existsByEstudoId(id)) {
            throw new ConflitoRegraException("ESTUDO_COM_CANDIDATOS",
                    "Não é possível excluir: o estudo já tem candidatos cadastrados");
        }
        // RF31: os vínculos (FK RESTRICT, sem cascata) saem junto com o estudo, na mesma transação
        vinculoRepository.deleteAll(vinculoRepository.findByEstudoId(id));
        estudoRepository.delete(estudo);
    }

    private void garantirVinculoDoResponsavel(Estudo estudo) {
        Usuario responsavel = estudo.getResponsavel();
        var papelAtual = vinculoRepository.papelDe(responsavel.getId(), estudo.getId());
        if (papelAtual.isPresent()) {
            if (papelAtual.get() != PapelVinculo.PESQUISADOR) {
                throw new ConflitoRegraException("PAPEL_CONFLITANTE_NO_ESTUDO",
                        "O responsável já é participante deste estudo e não pode ser pesquisador dele");
            }
            return;
        }
        UUID contaAtual = autorizacao.contaAtual();
        Usuario criadoPor = contaAtual == null ? null : usuarioRepository.findById(contaAtual).orElse(null);
        vinculoRepository.save(new VinculoEstudo(responsavel, estudo, PapelVinculo.PESQUISADOR, criadoPor));
    }

    private void preencher(Estudo estudo, EstudoRequest dados) {
        if (dados.dataInicio() != null && dados.dataFim() != null
                && dados.dataFim().isBefore(dados.dataInicio())) {
            throw new RegraNegocioException("A data final não pode ser anterior à data inicial");
        }
        Usuario responsavel = usuarioRepository.findById(dados.responsavelId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Responsável não encontrado: " + dados.responsavelId()));
        if (responsavel.getPerfil() != PerfilUsuario.PESQUISADOR) {
            throw new RegraNegocioException("O responsável pelo estudo deve ter o perfil de pesquisador");
        }
        estudo.setTitulo(dados.titulo());
        estudo.setObjetivo(dados.objetivo());
        estudo.setResponsavel(responsavel);
        estudo.setDataInicio(dados.dataInicio());
        estudo.setDataFim(dados.dataFim());
        estudo.setLimiteParticipantes(dados.limiteParticipantes());
    }
}
