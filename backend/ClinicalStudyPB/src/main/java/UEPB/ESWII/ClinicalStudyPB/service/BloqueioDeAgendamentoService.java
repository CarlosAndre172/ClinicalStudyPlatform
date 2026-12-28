package UEPB.ESWII.ClinicalStudyPB.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.domain.model.Participacao;
import UEPB.ESWII.ClinicalStudyPB.repository.ParticipacaoRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.UsuarioRepository;

/** RF23 (T180): concentra a ordem dos bloqueios dos fluxos que gravam horário. */
@Service
public class BloqueioDeAgendamentoService {

    private final ParticipacaoRepository participacoes;
    private final UsuarioRepository usuarios;

    public BloqueioDeAgendamentoService(ParticipacaoRepository participacoes, UsuarioRepository usuarios) {
        this.participacoes = participacoes;
        this.usuarios = usuarios;
    }

    /**
     * Bloqueia primeiro a conta vinculada (se existir) e depois a participação.
     * A transação de escrita deve estar aberta e manter os bloqueios até o commit.
     *
     * @param participacaoId participação que receberá o agendamento ou reagendamento
     * @return participação bloqueada
     * @throws RecursoNaoEncontradoException se a participação ou conta não existir
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Participacao bloquearParticipacao(UUID participacaoId) {
        var ids = participacoes.identificadores(participacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Participação não encontrada: " + participacaoId));
        if (ids.getContaId() != null) {
            usuarios.buscarComBloqueio(ids.getContaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Conta do participante não encontrada."));
        }
        return participacoes.buscarComBloqueio(ids.getParticipacaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Participação não encontrada: " + participacaoId));
    }
}
