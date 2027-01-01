package UEPB.ESWII.ClinicalStudyPB.domain.regra;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.SituacaoVisita;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;

/** RF23 (T180): compara horários de visitas sem depender de persistência ou do Spring. */
public final class RegraConflitoDeHorario {

    private RegraConflitoDeHorario() {
    }

    /** Intervalo com início inclusivo e término exclusivo. */
    public record Intervalo(LocalDateTime inicio, LocalDateTime termino) {

        public Intervalo {
            Objects.requireNonNull(inicio);
            Objects.requireNonNull(termino);
            if (!inicio.isBefore(termino)) {
                throw new IllegalArgumentException("O término deve ser posterior ao início.");
            }
        }

        /**
         * Calcula o término a partir do início e da duração da visita.
         *
         * @param inicio início da visita
         * @param duracaoMinutos duração em minutos
         * @return intervalo da visita
         * @throws UEPB.ESWII.ClinicalStudyPB.service.ValidacaoRegraException se a duração for inválida
         */
        public static Intervalo de(LocalDateTime inicio, int duracaoMinutos) {
            DuracaoDeVisita.valida(duracaoMinutos);
            return new Intervalo(inicio, inicio.plusMinutes(duracaoMinutos));
        }
    }

    /**
     * Verifica se os intervalos se sobrepõem (RQ-T180-01).
     * Uma visita pode começar exatamente quando outra termina.
     *
     * @param a primeiro intervalo
     * @param b segundo intervalo
     * @return verdadeiro quando houver sobreposição
     */
    public static boolean conflitam(Intervalo a, Intervalo b) {
        return a.inicio().isBefore(b.termino()) && b.inicio().isBefore(a.termino());
    }

    /**
     * Busca a primeira visita em conflito na ordem da lista (RQ-T180-02).
     * Visitas canceladas e a própria visita no reagendamento não bloqueiam o horário.
     *
     * @param novo intervalo pretendido
     * @param existentes visitas da mesma pessoa
     * @param ignorarVisitaId id da visita reagendada, ou nulo no agendamento
     * @return primeira visita em conflito, ou vazio se o horário estiver livre
     */
    public static Optional<VisitaAgendada> primeiroConflito(Intervalo novo,
            List<VisitaAgendada> existentes, UUID ignorarVisitaId) {
        return existentes.stream()
                .filter(visita -> visita.getSituacao() != SituacaoVisita.CANCELADA)
                .filter(visita -> ignorarVisitaId == null || !ignorarVisitaId.equals(visita.getId()))
                .filter(visita -> conflitam(novo,
                        new Intervalo(visita.getDataHoraAgendada(), visita.dataHoraTermino())))
                .findFirst();
    }
}
