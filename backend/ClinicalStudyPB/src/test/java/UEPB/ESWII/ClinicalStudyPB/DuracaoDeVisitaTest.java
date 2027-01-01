package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaPlanejada;
import UEPB.ESWII.ClinicalStudyPB.domain.regra.DuracaoDeVisita;
import UEPB.ESWII.ClinicalStudyPB.service.ValidacaoRegraException;

/** T178 (RF23): limites da duração, valor padrão das entidades e término calculado. */
class DuracaoDeVisitaTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 60, 1440})
    @DisplayName("Aceita os limites inclusivos e o valor padrão")
    void aceitaDuracaoValida(int duracao) {
        assertThatCode(() -> DuracaoDeVisita.valida(duracao)).doesNotThrowAnyException();

        VisitaPlanejada planejada = new VisitaPlanejada();
        VisitaAgendada agendada = new VisitaAgendada();
        planejada.setDuracaoMinutos(duracao);
        agendada.setDuracaoMinutos(duracao);

        assertThat(planejada.getDuracaoMinutos()).isEqualTo(duracao);
        assertThat(agendada.getDuracaoMinutos()).isEqualTo(duracao);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 0, 1441})
    @DisplayName("Recusa duração ausente ou fora dos limites com o código DURACAO_INVALIDA")
    void rejeitaDuracaoInvalida(Integer duracao) {
        assertThatThrownBy(() -> DuracaoDeVisita.valida(duracao))
                .isInstanceOfSatisfying(ValidacaoRegraException.class,
                        erro -> {
                            assertThat(erro.getCodigo()).isEqualTo("DURACAO_INVALIDA");
                            assertThat(erro.getMessage()).isEqualTo("A duração deve ser de 1 a 1440 minutos.");
                        });
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1441})
    @DisplayName("O domínio recusa duração inválida e preserva o valor anterior")
    void entidadesRejeitamDuracaoInvalida(int duracao) {
        VisitaPlanejada planejada = new VisitaPlanejada();
        VisitaAgendada agendada = new VisitaAgendada();

        assertThatThrownBy(() -> planejada.setDuracaoMinutos(duracao))
                .isInstanceOf(ValidacaoRegraException.class);
        assertThatThrownBy(() -> agendada.setDuracaoMinutos(duracao))
                .isInstanceOf(ValidacaoRegraException.class);

        assertThat(planejada.getDuracaoMinutos()).isEqualTo(60);
        assertThat(agendada.getDuracaoMinutos()).isEqualTo(60);
    }

    @Test
    @DisplayName("As duas entidades nascem com duração de 60 minutos")
    void duracaoPadrao() {
        assertThat(new VisitaPlanejada().getDuracaoMinutos()).isEqualTo(60);
        assertThat(new VisitaAgendada().getDuracaoMinutos()).isEqualTo(60);
    }

    @Test
    @DisplayName("O término calculado pode passar para o dia seguinte")
    void calculaTermino() {
        VisitaAgendada agendada = new VisitaAgendada();
        agendada.setDataHoraAgendada(LocalDateTime.of(2026, 12, 28, 23, 30));
        agendada.setDuracaoMinutos(90);

        assertThat(agendada.dataHoraTermino()).isEqualTo(LocalDateTime.of(2026, 12, 29, 1, 0));
    }
}
