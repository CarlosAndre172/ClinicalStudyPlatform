package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.AgendaItemResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.MinhaVisitaResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VisitaAgendadaResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VisitaDoParticipanteResponse;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Candidato;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Estudo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Participacao;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Usuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaPlanejada;
import UEPB.ESWII.ClinicalStudyPB.service.SelosDaVisita;

/** RF23 (T181): os DTOs usam a duração da visita agendada e o término calculado pelo domínio. */
class VisitaHorarioDtoTest {

    private static final Clock RECIFE = Clock.fixed(Instant.parse("2026-11-20T12:00:00Z"),
            ZoneId.of("America/Recife"));

    @Test
    void mesmoTerminoNaAgendaNoAppENoDetalheNaViradaDoDia() {
        VisitaAgendada visita = visita(LocalDateTime.of(2026, 11, 20, 23, 30), 90);
        conferirDtos(visita, RECIFE, OffsetDateTime.parse("2026-11-21T01:00:00-03:00"));
    }

    @Test
    void semAgendamentoTrazDuracaoPrevistaESemTermino() {
        VisitaAgendada visita = visita(LocalDateTime.of(2026, 11, 20, 9, 0), 90);
        VisitaDoParticipanteResponse resposta = VisitaDoParticipanteResponse.de(
                visita.getVisitaPlanejada(), visita.getParticipacao(), null);

        assertThat(resposta.duracaoMinutos()).isEqualTo(45);
        assertThat(resposta.dataHoraTermino()).isNull();
        assertThat(resposta.agendamento()).isNull();
    }

    @Test
    void converteTerminoDoDominioComOffsetDaZonaNaMudancaDeHorarioDeVerao() {
        Clock novaYork = Clock.fixed(Instant.parse("2026-03-08T06:00:00Z"), ZoneId.of("America/New_York"));
        VisitaAgendada visita = visita(LocalDateTime.of(2026, 3, 8, 1, 30), 120);

        // A regra RF23 compara horários locais. O offset do término depende da zona nessa data.
        assertThat(VisitaAgendadaResponse.de(visita, novaYork).dataHora())
                .isEqualTo(OffsetDateTime.parse("2026-03-08T01:30:00-05:00"));
        conferirDtos(visita, novaYork, OffsetDateTime.parse("2026-03-08T03:30:00-04:00"));
    }

    private static void conferirDtos(VisitaAgendada visita, Clock clock, OffsetDateTime termino) {
        VisitaAgendadaResponse agendada = VisitaAgendadaResponse.de(visita, clock);
        AgendaItemResponse agenda = AgendaItemResponse.de(visita, clock);
        MinhaVisitaResponse app = MinhaVisitaResponse.de(visita, List.of(), SelosDaVisita.semAcoes(false), clock);
        VisitaDoParticipanteResponse detalhe = VisitaDoParticipanteResponse.de(
                visita.getVisitaPlanejada(), visita.getParticipacao(), agendada);

        assertThat(List.of(agendada.duracaoMinutos(), agenda.duracaoMinutos(), app.duracaoMinutos(),
                detalhe.duracaoMinutos())).containsOnly(visita.getDuracaoMinutos());
        assertThat(List.of(agendada.dataHoraTermino(), agenda.dataHoraTermino(), app.dataHoraTermino(),
                detalhe.dataHoraTermino())).containsOnly(termino);
        assertThat(detalhe.agendamento()).isEqualTo(agendada);
    }

    private static VisitaAgendada visita(LocalDateTime inicio, int duracao) {
        Participacao participacao = new Participacao();
        participacao.setEstudo(new Estudo());
        participacao.setCandidato(new Candidato());
        participacao.setDataInclusao(LocalDate.of(2026, 1, 1));

        VisitaPlanejada prevista = new VisitaPlanejada();
        prevista.setDuracaoMinutos(45);

        VisitaAgendada visita = new VisitaAgendada();
        visita.setParticipacao(participacao);
        visita.setVisitaPlanejada(prevista);
        visita.setDataHoraAgendada(inicio);
        visita.setDuracaoMinutos(duracao);
        Usuario autor = new Usuario();
        autor.setNome("Coordenador fictício");
        visita.setCriadoPor(autor);
        visita.setAlteradoPor(autor);
        return visita;
    }
}
