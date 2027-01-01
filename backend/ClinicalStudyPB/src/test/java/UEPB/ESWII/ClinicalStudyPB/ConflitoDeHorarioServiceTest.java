package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelNoEstudo;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.SituacaoVisita;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Estudo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Participacao;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaPlanejada;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.DuracaoDeVisita;
import UEPB.ESWII.ClinicalStudyPB.repository.VisitaAgendadaRepository;
import UEPB.ESWII.ClinicalStudyPB.security.AutorizacaoPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.service.ConflitoDeHorarioService;
import UEPB.ESWII.ClinicalStudyPB.service.ConflitoRegraException;
import UEPB.ESWII.ClinicalStudyPB.service.ValidacaoRegraException;

/** RF23 (T180): janela de busca e aplicação da regra de conflito no serviço. */
class ConflitoDeHorarioServiceTest {

    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-12-29T12:00:00Z"),
            ZoneId.of("America/Recife"));
    private static final LocalDateTime INICIO = LocalDateTime.now(RELOGIO);
    private static final int DURACAO = 60;

    private final UUID participacaoId = UUID.randomUUID();
    private VisitaAgendadaRepository visitas;
    private ConflitoDeHorarioService service;
    private AutorizacaoPorEstudo autorizacao;

    @BeforeEach
    void preparar() {
        visitas = mock(VisitaAgendadaRepository.class);
        autorizacao = mock(AutorizacaoPorEstudo.class);
        when(autorizacao.papelDe(any())).thenReturn(PapelNoEstudo.NENHUM);
        service = new ConflitoDeHorarioService(visitas, autorizacao, RELOGIO);
    }

    @Test
    @DisplayName("Busca a partir da duração máxima anterior ao início até o término pretendido")
    void consultaPeriodo() {
        when(visitas.daPessoaNoPeriodo(participacaoId, INICIO.minusMinutes(DuracaoDeVisita.MAXIMA),
                INICIO.plusMinutes(90))).thenReturn(List.of());

        assertThatCode(() -> service.verificar(participacaoId, INICIO, 90, null))
                .doesNotThrowAnyException();

        verify(visitas).daPessoaNoPeriodo(participacaoId, INICIO.minusMinutes(DuracaoDeVisita.MAXIMA),
                INICIO.plusMinutes(90));
    }

    @Test
    @DisplayName("Rejeita visita longa iniciada no dia anterior que ainda ocupa o horário")
    void rejeitaConflito() {
        VisitaAgendada longa = visita(INICIO.minusMinutes(1439), 1440, SituacaoVisita.AGENDADA);
        resultadoDaConsulta(longa);

        assertThatThrownBy(() -> service.verificar(participacaoId, INICIO, DURACAO, null))
                .isInstanceOfSatisfying(ConflitoRegraException.class,
                        erro -> assertThat(erro.getCodigo())
                                .isEqualTo("CONFLITO_DE_HORARIO"));
    }

    @Test
    @DisplayName("Aceita uma visita que começa no término da anterior")
    void aceitaAdjacente() {
        resultadoDaConsulta(visita(INICIO.minusHours(2), 120, SituacaoVisita.AGENDADA));

        assertThatCode(() -> service.verificar(participacaoId, INICIO, DURACAO, null))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Não bloqueia por visita cancelada ou pela própria visita no reagendamento")
    void ignoraVisitas() {
        VisitaAgendada propria = visita(INICIO, 60, SituacaoVisita.AGENDADA);
        resultadoDaConsulta(propria, visita(INICIO, 60, SituacaoVisita.CANCELADA));

        assertThatCode(() -> service.verificar(participacaoId, INICIO, DURACAO, propria.getId()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RQ-T183-05: ignorar a própria visita não permite conflito com outra")
    void reagendamentoIgnoraSomenteAPropria() {
        VisitaAgendada propria = visita(INICIO, 60, SituacaoVisita.AGENDADA);
        VisitaAgendada outra = visita(INICIO.plusMinutes(30), 60, SituacaoVisita.AGENDADA);
        when(autorizacao.papelDe(outra.getParticipacao().getEstudo().getId()))
                .thenReturn(PapelNoEstudo.COORDENADOR);
        resultadoDaConsulta(propria, outra);

        assertThatThrownBy(() -> service.verificar(participacaoId, INICIO, DURACAO, propria.getId()))
                .isInstanceOfSatisfying(ConflitoRegraException.class, erro -> {
                    assertThat(erro.getCodigo()).isEqualTo("CONFLITO_DE_HORARIO");
                    assertThat(erro.getDetalhes()).containsEntry("visitaAgendadaId", outra.getId());
                });
    }

    @Test
    @DisplayName("Recusa duração inválida sem consultar o banco")
    void rejeitaDuracaoInvalida() {
        assertThatThrownBy(() -> service.verificar(participacaoId, INICIO, 0, null))
                .isInstanceOf(ValidacaoRegraException.class);

        verifyNoInteractions(visitas);
    }

    @Test
    @DisplayName("RF23: devolve os cinco detalhes do conflito quando há leitura do estudo")
    void informaConflitoAutorizado() {
        VisitaAgendada existente = visita(INICIO.minusMinutes(30), 90, SituacaoVisita.AGENDADA);
        when(autorizacao.papelDe(existente.getParticipacao().getEstudo().getId()))
                .thenReturn(PapelNoEstudo.PESQUISADOR);
        resultadoDaConsulta(existente);

        assertThatThrownBy(() -> service.verificar(participacaoId, INICIO, DURACAO, null))
                .isInstanceOfSatisfying(ConflitoRegraException.class, erro -> {
                    assertThat(erro.getCodigo()).isEqualTo("CONFLITO_DE_HORARIO");
                    assertThat(erro.getMessage()).contains("Retorno ficticio", "Estudo ficticio");
                    assertThat(erro.getDetalhes()).containsOnlyKeys("visitaAgendadaId", "visitaNome", "estudoTitulo",
                            "dataHora", "dataHoraTermino")
                            .containsEntry("visitaAgendadaId", existente.getId())
                            .containsEntry("visitaNome", "Retorno ficticio")
                            .containsEntry("estudoTitulo", "Estudo ficticio")
                            .containsEntry("dataHora", existente.getDataHoraAgendada()
                                    .atZone(RELOGIO.getZone()).toOffsetDateTime())
                            .containsEntry("dataHoraTermino", existente.dataHoraTermino()
                                    .atZone(RELOGIO.getZone()).toOffsetDateTime());
                });
    }

    @Test
    @DisplayName("RF31: recusa conflito sem revelar dados do estudo não legível")
    void ocultaConflitoSemLeitura() {
        VisitaAgendada existente = visita(INICIO, 60, SituacaoVisita.AGENDADA);
        resultadoDaConsulta(existente);

        assertThatThrownBy(() -> service.verificar(participacaoId, INICIO, DURACAO, null))
                .isInstanceOfSatisfying(ConflitoRegraException.class, erro -> {
                    assertThat(erro.getCodigo()).isEqualTo("CONFLITO_DE_HORARIO");
                    assertThat(erro.getMessage()).isEqualTo(
                            "O horário pretendido conflita com outra visita do participante.");
                    assertThat(erro.getDetalhes()).isEmpty();
                });
    }

    private void resultadoDaConsulta(VisitaAgendada... existentes) {
        when(visitas.daPessoaNoPeriodo(participacaoId, INICIO.minusMinutes(DuracaoDeVisita.MAXIMA),
                INICIO.plusMinutes(DURACAO))).thenReturn(List.of(existentes));
    }

    private static VisitaAgendada visita(LocalDateTime inicio, int duracao, SituacaoVisita situacao) {
        Estudo estudo = new Estudo();
        estudo.setId(UUID.randomUUID());
        estudo.setTitulo("Estudo ficticio");
        Participacao participacao = new Participacao();
        participacao.setEstudo(estudo);
        VisitaPlanejada prevista = new VisitaPlanejada();
        prevista.setNome("Retorno ficticio");
        prevista.setEstudo(estudo);
        VisitaAgendada visita = new VisitaAgendada();
        visita.setParticipacao(participacao);
        visita.setVisitaPlanejada(prevista);
        visita.setId(UUID.randomUUID());
        visita.setDataHoraAgendada(inicio);
        visita.setDuracaoMinutos(duracao);
        visita.setSituacao(situacao);
        return visita;
    }
}
