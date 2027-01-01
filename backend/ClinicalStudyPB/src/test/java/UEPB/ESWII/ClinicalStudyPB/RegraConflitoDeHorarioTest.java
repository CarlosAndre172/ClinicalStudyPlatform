package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.SituacaoVisita;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.RegraConflitoDeHorario;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.RegraConflitoDeHorario.Intervalo;
import UEPB.ESWII.ClinicalStudyPB.service.ValidacaoRegraException;

/** RF23 (T180): comparação de intervalos e seleção da visita em conflito, sem Spring. */
class RegraConflitoDeHorarioTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 29, 9, 0);

    @ParameterizedTest(name = "Deslocamento {0} min, duração {1} min: conflito = {2}")
    @CsvSource({
            "-61, 60, false",
            "-60, 60, false",
            "-59, 60, true",
            "-30, 120, true",
            "0, 60, true",
            "15, 30, true",
            "59, 60, true",
            "60, 60, false",
            "61, 60, false",
            "-1, 1, false",
            "0, 1, true",
            "59, 1, true",
            "60, 1, false"
    })
    @DisplayName("Compara intervalos adjacentes, separados, sobrepostos, contidos e iguais")
    void comparaIntervalos(int deslocamento, int duracao, boolean esperado) {
        Intervalo existente = Intervalo.de(INICIO, 60);
        Intervalo novo = Intervalo.de(INICIO.plusMinutes(deslocamento), duracao);

        assertThat(RegraConflitoDeHorario.conflitam(existente, novo)).isEqualTo(esperado);
        assertThat(RegraConflitoDeHorario.conflitam(novo, existente)).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Considera a duração de uma visita que termina no dia seguinte")
    void conflitoEntreDias() {
        Intervalo existente = Intervalo.de(INICIO.withHour(23).withMinute(30), 90);

        assertThat(existente.termino()).isEqualTo(INICIO.plusDays(1).withHour(1));
        assertThat(RegraConflitoDeHorario.conflitam(existente,
                Intervalo.de(existente.termino().minusMinutes(1), 60))).isTrue();
        assertThat(RegraConflitoDeHorario.conflitam(existente,
                Intervalo.de(existente.termino(), 60))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 1440})
    @DisplayName("Calcula o término nos limites válidos da duração")
    void calculaTermino(int duracao) {
        assertThat(Intervalo.de(INICIO, duracao).termino()).isEqualTo(INICIO.plusMinutes(duracao));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 1441})
    @DisplayName("Reutiliza a validação de duração do RF23")
    void rejeitaDuracaoInvalida(int duracao) {
        assertThatThrownBy(() -> Intervalo.de(INICIO, duracao))
                .isInstanceOfSatisfying(ValidacaoRegraException.class,
                        erro -> assertThat(erro.getCodigo()).isEqualTo("DURACAO_INVALIDA"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Não permite construir um intervalo vazio ou invertido")
    void rejeitaIntervaloInvalido(int deslocamento) {
        assertThatThrownBy(() -> new Intervalo(INICIO, INICIO.plusMinutes(deslocamento)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @EnumSource(value = SituacaoVisita.class, names = {"AGENDADA", "REALIZADA", "AUSENTE"})
    @DisplayName("Visitas não canceladas ocupam o horário")
    void visitasOcupamHorario(SituacaoVisita situacao) {
        VisitaAgendada existente = visita(INICIO, 60, situacao);

        assertThat(RegraConflitoDeHorario.primeiroConflito(
                Intervalo.de(INICIO.plusMinutes(30), 60), List.of(existente), null))
                .contains(existente);
    }

    @Test
    @DisplayName("Visita cancelada e a própria visita no reagendamento não bloqueiam")
    void ignoraCanceladaEPropriaVisita() {
        VisitaAgendada cancelada = visita(INICIO, 60, SituacaoVisita.CANCELADA);
        VisitaAgendada propria = visita(INICIO, 60, SituacaoVisita.AGENDADA);

        assertThat(RegraConflitoDeHorario.primeiroConflito(
                Intervalo.de(INICIO, 60), List.of(cancelada, propria), propria.getId()))
                .isEmpty();
    }

    @Test
    @DisplayName("Reagendamento ignora apenas a própria visita e retorna o primeiro conflito válido")
    void encontraPrimeiroConflito() {
        VisitaAgendada propria = visita(INICIO, 60, SituacaoVisita.AGENDADA);
        VisitaAgendada cancelada = visita(INICIO, 60, SituacaoVisita.CANCELADA);
        VisitaAgendada adjacente = visita(INICIO.minusHours(1), 60, SituacaoVisita.AGENDADA);
        VisitaAgendada conflito = visita(INICIO.plusMinutes(30), 60, SituacaoVisita.AGENDADA);
        VisitaAgendada outroConflito = visita(INICIO.plusMinutes(45), 60, SituacaoVisita.AGENDADA);

        assertThat(RegraConflitoDeHorario.primeiroConflito(
                Intervalo.de(INICIO, 60),
                List.of(propria, cancelada, adjacente, conflito, outroConflito), propria.getId()))
                .contains(conflito);
    }

    @Test
    @DisplayName("Aceita agendamento imediatamente após uma visita de duração superior a 60 minutos")
    void aceitaHorarioLivre() {
        VisitaAgendada existente = visita(INICIO, 120, SituacaoVisita.AGENDADA);
        List<VisitaAgendada> existentes = List.of(existente);

        assertThat(RegraConflitoDeHorario.primeiroConflito(
                Intervalo.de(INICIO.plusMinutes(119), 60), existentes, null)).contains(existente);
        assertThat(RegraConflitoDeHorario.primeiroConflito(
                Intervalo.de(INICIO.plusMinutes(120), 60), existentes, null)).isEmpty();
        assertThat(RegraConflitoDeHorario.primeiroConflito(
                Intervalo.de(INICIO, 60), List.of(), null)).isEmpty();
    }

    private static VisitaAgendada visita(LocalDateTime inicio, int duracao, SituacaoVisita situacao) {
        VisitaAgendada visita = new VisitaAgendada();
        visita.setId(UUID.randomUUID());
        visita.setDataHoraAgendada(inicio);
        visita.setDuracaoMinutos(duracao);
        visita.setSituacao(situacao);
        return visita;
    }
}
