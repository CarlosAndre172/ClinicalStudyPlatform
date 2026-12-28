package UEPB.ESWII.ClinicalStudyPB.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.domain.model.Estudo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.DuracaoDeVisita;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.RegraConflitoDeHorario;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.RegraConflitoDeHorario.Intervalo;
import UEPB.ESWII.ClinicalStudyPB.repository.VisitaAgendadaRepository;
import UEPB.ESWII.ClinicalStudyPB.security.AutorizacaoPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.security.Operacao;

/** RF23 (T180): verifica o conflito de horários entre as visitas da mesma pessoa. */
@Service
public class ConflitoDeHorarioService {

    private static final DateTimeFormatter FORMATO_HORARIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VisitaAgendadaRepository visitas;
    private final AutorizacaoPorEstudo autorizacao;
    private final Clock clock;

    public ConflitoDeHorarioService(VisitaAgendadaRepository visitas, AutorizacaoPorEstudo autorizacao, Clock clock) {
        this.visitas = visitas;
        this.autorizacao = autorizacao;
        this.clock = clock;
    }

    /**
     * Verifica se o horário pretendido está livre (RQ-T180-03 e 04).
     * Nos fluxos de escrita, deve ser chamado dentro da transação, após os bloqueios e as regras do RF12.
     *
     * @param participacaoId participação para a qual se pretende agendar a visita
     * @param inicio início pretendido
     * @param duracao duração em minutos
     * @param ignorarVisitaId visita que está sendo reagendada, ou nulo no agendamento
     * @throws ConflitoRegraException se houver sobreposição com outra visita
     */
    @Transactional(readOnly = true)
    public void verificar(UUID participacaoId, LocalDateTime inicio, int duracao, UUID ignorarVisitaId) {
        Intervalo novo = Intervalo.de(inicio, duracao);
        List<VisitaAgendada> existentes = visitas.daPessoaNoPeriodo(participacaoId,
                inicio.minusMinutes(DuracaoDeVisita.MAXIMA), novo.termino());

        RegraConflitoDeHorario.primeiroConflito(novo, existentes, ignorarVisitaId)
                .ifPresent(visita -> {
                    throw criarConflito(visita);
                });
    }

    /** RF23/RF31: o conflito bloqueia sempre, mas só revela dados de um estudo que o autor pode ler. */
    private ConflitoRegraException criarConflito(VisitaAgendada visita) {
        Estudo estudo = visita.getParticipacao().getEstudo();
        if (!AutorizacaoPorEstudo.permite(autorizacao.papelDe(estudo.getId()), Operacao.LER)) {
            return new ConflitoRegraException("CONFLITO_DE_HORARIO",
                    "O horário pretendido conflita com outra visita do participante.");
        }

        String visitaNome = visita.getVisitaPlanejada().getNome();
        String estudoTitulo = estudo.getTitulo();
        OffsetDateTime inicio = visita.getDataHoraAgendada().atZone(clock.getZone()).toOffsetDateTime();
        OffsetDateTime termino = visita.dataHoraTermino().atZone(clock.getZone()).toOffsetDateTime();
        String mensagem = String.format("Conflito de horário com «%s» (%s), de %s a %s.",
                visitaNome, estudoTitulo, inicio.format(FORMATO_HORARIO), termino.format(FORMATO_HORARIO));

        return new ConflitoRegraException("CONFLITO_DE_HORARIO", mensagem, Map.of(
                "visitaAgendadaId", visita.getId(),
                "visitaNome", visitaNome,
                "estudoTitulo", estudoTitulo,
                "dataHora", inicio,
                "dataHoraTermino", termino));
    }
}
