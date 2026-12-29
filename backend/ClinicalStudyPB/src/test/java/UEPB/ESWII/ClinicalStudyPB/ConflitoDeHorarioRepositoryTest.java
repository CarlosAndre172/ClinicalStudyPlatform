package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.domain.model.VisitaAgendada;
import UEPB.ESWII.ClinicalStudyPB.repository.VisitaAgendadaRepository;
import UEPB.ESWII.ClinicalStudyPB.service.ConflitoDeHorarioService;
import UEPB.ESWII.ClinicalStudyPB.service.ConflitoRegraException;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento;

/** RF23 (T180): consulta real por conta ou participação, com isolamento dos dados. */
@SpringBootTest
@Transactional
class ConflitoDeHorarioRepositoryTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 29, 9, 0);
    private static final LocalDateTime LIMITE_INFERIOR = INICIO.minusMinutes(1440);
    private static final LocalDateTime TERMINO = INICIO.plusHours(1);
    private static final String COORDENADOR = "33333333-3333-4333-8333-333333333333";

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private VisitaAgendadaRepository visitas;
    @Autowired
    private ConflitoDeHorarioService service;

    @Test
    @DisplayName("Conta vinculada encontra visitas da mesma pessoa em estudos diferentes, não de outras pessoas")
    void buscaEntreEstudos() {
        UUID conta = criarConta();
        UUID outraConta = criarConta();
        UUID estudoA = criarEstudo();
        UUID estudoB = criarEstudo();
        UUID participacaoA = criarParticipacao(estudoA, conta);
        UUID participacaoB = criarParticipacao(estudoB, conta);
        UUID outraPessoa = criarParticipacao(estudoB, outraConta);
        UUID semConta = criarParticipacao(estudoB, null);

        UUID visitaA = inserirVisita(estudoA, participacaoA, 1, INICIO.minusHours(1), 60, "AGENDADA");
        UUID visitaB = inserirVisita(estudoB, participacaoB, 1, INICIO.plusMinutes(30), 60, "AGENDADA");
        inserirVisita(estudoB, outraPessoa, 2, INICIO, 60, "AGENDADA");
        inserirVisita(estudoB, semConta, 3, INICIO, 60, "AGENDADA");

        List<VisitaAgendada> encontradas = consultar(participacaoA);
        assertThat(encontradas).extracting(VisitaAgendada::getId).containsExactly(visitaA, visitaB);
        assertThat(encontradas).allSatisfy(visita -> {
            assertThat(Hibernate.isInitialized(visita.getVisitaPlanejada())).isTrue();
            assertThat(Hibernate.isInitialized(visita.getParticipacao())).isTrue();
            assertThat(Hibernate.isInitialized(visita.getParticipacao().getEstudo())).isTrue();
        });

        // A visita local termina exatamente no início pretendido; a outra participação causa a recusa.
        assertThatThrownBy(() -> service.verificar(participacaoA, INICIO, 60, null))
                .isInstanceOfSatisfying(ConflitoRegraException.class,
                        erro -> assertThat(erro.getCodigo()).isEqualTo("CONFLITO_DE_HORARIO"));
    }

    @Test
    @DisplayName("Sem conta, considera apenas a participação, nunca outras pessoas também sem conta")
    void buscaSemConta() {
        UUID estudo = criarEstudo();
        UUID participacao = criarParticipacao(estudo, null);
        UUID outraParticipacao = criarParticipacao(estudo, null);
        UUID participacaoComConta = criarParticipacao(estudo, criarConta());

        UUID propria = inserirVisita(estudo, participacao, 1, INICIO, 60, "AGENDADA");
        inserirVisita(estudo, outraParticipacao, 2, INICIO, 60, "AGENDADA");
        inserirVisita(estudo, participacaoComConta, 3, INICIO, 60, "AGENDADA");

        assertThat(consultar(participacao)).extracting(VisitaAgendada::getId).containsExactly(propria);
    }

    @Test
    @DisplayName("Filtra a faixa de possíveis conflitos e preserva realizadas e ausentes")
    void filtraPeriodoESituacao() {
        UUID estudo = criarEstudo();
        UUID participacao = criarParticipacao(estudo, null);

        inserirVisita(estudo, participacao, 1, LIMITE_INFERIOR.minusMinutes(1), 1440, "AGENDADA");
        UUID longa = inserirVisita(estudo, participacao, 2, LIMITE_INFERIOR, 1440, "AGENDADA");
        UUID realizada = inserirVisita(estudo, participacao, 3, INICIO.minusMinutes(30), 60, "REALIZADA");
        UUID ausente = inserirVisita(estudo, participacao, 4, INICIO, 60, "AUSENTE");
        inserirVisita(estudo, participacao, 5, INICIO, 60, "CANCELADA");
        inserirVisita(estudo, participacao, 6, TERMINO, 60, "AGENDADA");
        inserirVisita(estudo, participacao, 7, TERMINO.plusMinutes(1), 60, "AGENDADA");

        assertThat(consultar(participacao)).extracting(VisitaAgendada::getId)
                .containsExactly(longa, realizada, ausente);
    }

    @Test
    @DisplayName("RF31: conflito em estudo sem permissão de leitura bloqueia sem expor seus dados")
    void ocultaDadosDeOutroEstudo() {
        UUID conta = criarConta();
        UUID estudoA = criarEstudo();
        UUID estudoB = criarEstudo();
        UUID participacaoA = criarParticipacao(estudoA, conta);
        UUID participacaoB = criarParticipacao(estudoB, conta);
        UUID pesquisador = criarConta();
        jdbc.update("UPDATE usuarios SET perfil = 'PESQUISADOR' WHERE id = CAST(? AS UUID)",
                pesquisador.toString());
        CenarioRecrutamento.comVinculo(jdbc, pesquisador, estudoA, "PESQUISADOR");
        inserirVisita(estudoB, participacaoB, 1, INICIO, 60, "AGENDADA");

        try {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    pesquisador.toString(), null, List.of(new SimpleGrantedAuthority("ROLE_PESQUISADOR"))));

            assertThatThrownBy(() -> service.verificar(participacaoA, INICIO, 60, null))
                    .isInstanceOfSatisfying(ConflitoRegraException.class, erro -> {
                        assertThat(erro.getCodigo()).isEqualTo("CONFLITO_DE_HORARIO");
                        assertThat(erro.getDetalhes()).isEmpty();
                        assertThat(erro.getMessage()).isEqualTo(
                                "O horário pretendido conflita com outra visita do participante.");
                    });
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private List<VisitaAgendada> consultar(UUID participacao) {
        return visitas.daPessoaNoPeriodo(participacao, LIMITE_INFERIOR, TERMINO);
    }

    private UUID criarConta() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) "
                + "VALUES (CAST(? AS UUID), 'Pessoa ficticia T180', ?, 'x', 'PARTICIPANTE', TRUE)",
                id.toString(), id + "@clinicalstudy.test");
        return id;
    }

    private UUID criarEstudo() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, limite_participantes, status) "
                + "VALUES (CAST(? AS UUID), ?, 'Objetivo ficticio T180', CAST(? AS UUID), 10, 'RECRUTAMENTO')",
                id.toString(), "Estudo T180 " + id, CenarioRecrutamento.PESQUISADOR_ID);
        return id;
    }

    private UUID criarParticipacao(UUID estudo, UUID conta) {
        UUID candidato = UUID.randomUUID();
        UUID participacao = UUID.randomUUID();
        jdbc.update("INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, situacao, usuario_id) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, DATE '1990-01-01', 'INCLUIDO', CAST(? AS UUID))",
                candidato.toString(), estudo.toString(), "T180-" + candidato.toString().substring(0, 8),
                "Pessoa ficticia " + candidato, conta == null ? null : conta.toString());
        jdbc.update("INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id, situacao) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), DATE '2026-12-28', "
                + "CAST(? AS UUID), 'ATIVO')",
                participacao.toString(), candidato.toString(), estudo.toString(), COORDENADOR);
        return participacao;
    }

    private UUID inserirVisita(UUID estudo, UUID participacao, int dia, LocalDateTime inicio, int duracao,
            String situacao) {
        UUID prevista = UUID.randomUUID();
        UUID agendada = UUID.randomUUID();
        jdbc.update("INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem, duracao_minutos) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, 3, ?, ?)",
                prevista.toString(), estudo.toString(), "Visita ficticia " + dia, dia, dia, duracao);
        jdbc.update("INSERT INTO visitas_agendadas (id, participacao_id, visita_planejada_id, data_hora_agendada, "
                + "duracao_minutos, situacao, data_hora_realizada, motivo, versao, criado_por_id, criado_em, "
                + "alterado_por_id, alterado_em) VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), "
                + "?, ?, ?, ?, ?, 0, CAST(? AS UUID), CURRENT_TIMESTAMP, CAST(? AS UUID), CURRENT_TIMESTAMP)",
                agendada.toString(), participacao.toString(), prevista.toString(), Timestamp.valueOf(inicio),
                duracao, situacao, "REALIZADA".equals(situacao) ? Timestamp.valueOf(inicio) : null,
                "CANCELADA".equals(situacao) ? "Cancelamento ficticio" : null, COORDENADOR, COORDENADOR);
        return agendada;
    }
}
