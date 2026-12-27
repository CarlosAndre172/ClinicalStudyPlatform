package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import db.migration.V8_33_2__BackfillStudyMemberships;

/**
 * T171 (Sprint 5, PBI-33, RF31): a V8_33_1 cria {@code vinculos_estudo} e troca o índice de candidatos, e a V8_33_2
 * preenche os vínculos com os dados existentes sem tirar o acesso de ninguém (ajustes 1, 3 e 4 das convenções).
 */
class MigracaoVinculosTest {

    private static final String URL = "jdbc:h2:mem:%s;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;"
            + "DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
    private static final String SENHA = "$2a$10$SJRWKNMlegspfR9KsCXok.O/aW/G/jE.ygrRPv8wmEWtaULqxj5rG";
    private static final String PESQUISADOR_SEED = "22222222-2222-4222-8222-222222222222";

    private static Flyway flyway(SingleConnectionDataSource ds, String alvo) {
        return Flyway.configure().dataSource(ds).locations("classpath:db/migration").target(alvo).load();
    }

    private static long contar(JdbcTemplate jdbc, String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    /** Vínculos PESQUISADOR esperados: contas pesquisadoras ativas × estudos (RQ-T171-07, RQ-T171-11). */
    private static long pesquisadoresAtivosVezesEstudos(JdbcTemplate jdbc) {
        return contar(jdbc, "SELECT COUNT(*) FROM usuarios WHERE perfil = 'PESQUISADOR' AND ativo = TRUE")
                * contar(jdbc, "SELECT COUNT(*) FROM estudos");
    }

    @Test
    @DisplayName("(a) Banco vazio: todas as migrations sobem e os pesquisadores do seed ganham vínculo em cada estudo")
    void bancoVazio() {
        SingleConnectionDataSource ds = new SingleConnectionDataSource(URL.formatted("vinculos_vazio"), "sa", "", true);
        try {
            assertThat(flyway(ds, "latest").migrate().success).isTrue();
            JdbcTemplate jdbc = new JdbcTemplate(ds);

            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE papel = 'PESQUISADOR'"))
                    .isEqualTo(pesquisadoresAtivosVezesEstudos(jdbc));
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE papel = 'PARTICIPANTE'")).isZero();
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE criado_por_id IS NOT NULL")).isZero();
        } finally {
            ds.destroy();
        }
    }

    @Test
    @DisplayName("(b) Banco populado até a V7_30_1: contagens conferem, conta nos dois papéis fica PARTICIPANTE e "
            + "rodar o preenchimento de novo não duplica")
    void bancoPopuladoPreservaOsAcessos() throws Exception {
        SingleConnectionDataSource ds = new SingleConnectionDataSource(URL.formatted("vinculos_populado"), "sa", "", true);
        try {
            flyway(ds, "7.30.1").migrate();
            JdbcTemplate jdbc = new JdbcTemplate(ds);

            UUID estudoA = estudo(jdbc, "Estudo A (T171)");
            UUID estudoB = estudo(jdbc, "Estudo B (T171)");
            UUID outroPesquisador = conta(jdbc, "PESQUISADOR", true);
            UUID participante = conta(jdbc, "PARTICIPANTE", true);
            UUID participanteSemParticipacao = conta(jdbc, "PARTICIPANTE", true);
            // dado improvável (RQ-T171-09): conta pesquisadora que também é participante do estudo B
            UUID doisPapeis = conta(jdbc, "PESQUISADOR", true);
            incluir(jdbc, candidato(jdbc, estudoA, participante), estudoA);
            candidato(jdbc, estudoA, participanteSemParticipacao);
            incluir(jdbc, candidato(jdbc, estudoB, doisPapeis), estudoB);
            candidato(jdbc, estudoB, null);

            long usuariosAntes = contar(jdbc, "SELECT COUNT(*) FROM usuarios");
            long candidatosAntes = contar(jdbc, "SELECT COUNT(*) FROM candidatos");
            long participacoesAntes = contar(jdbc, "SELECT COUNT(*) FROM participacoes");
            long esperadoPesquisador = pesquisadoresAtivosVezesEstudos(jdbc) - 1;
            long esperadoParticipante = contar(jdbc, "SELECT COUNT(*) FROM (SELECT DISTINCT c.usuario_id, c.estudo_id "
                    + "FROM candidatos c JOIN participacoes p ON p.candidato_id = c.id WHERE c.usuario_id IS NOT NULL) x");
            assertThat(esperadoParticipante).isEqualTo(2);

            assertThat(flyway(ds, "latest").migrate().success).isTrue();

            assertThat(contar(jdbc, "SELECT COUNT(*) FROM usuarios")).isEqualTo(usuariosAntes);
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM candidatos")).isEqualTo(candidatosAntes);
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM participacoes")).isEqualTo(participacoesAntes);
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE papel = 'PESQUISADOR'"))
                    .isEqualTo(esperadoPesquisador);
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE papel = 'PARTICIPANTE'"))
                    .isEqualTo(esperadoParticipante);
            assertThat(papel(jdbc, PESQUISADOR_SEED, estudoA)).isEqualTo("PESQUISADOR");
            assertThat(papel(jdbc, outroPesquisador.toString(), estudoB)).isEqualTo("PESQUISADOR");
            assertThat(papel(jdbc, participante.toString(), estudoA)).isEqualTo("PARTICIPANTE");
            assertThat(papel(jdbc, doisPapeis.toString(), estudoA)).isEqualTo("PESQUISADOR");
            assertThat(papel(jdbc, doisPapeis.toString(), estudoB)).isEqualTo("PARTICIPANTE");
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID)",
                    participanteSemParticipacao.toString())).isZero();
            // nenhum pesquisador ativo ficou sem vínculo em algum estudo (fora o caso dos dois papéis)
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM usuarios u CROSS JOIN estudos e WHERE u.perfil = 'PESQUISADOR' "
                    + "AND u.ativo = TRUE AND NOT EXISTS (SELECT 1 FROM vinculos_estudo v WHERE v.usuario_id = u.id "
                    + "AND v.estudo_id = e.id)")).isZero();

            long total = contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo");
            try (Connection conexao = ds.getConnection()) {
                var deNovo = V8_33_2__BackfillStudyMemberships.preencher(conexao);
                assertThat(deNovo.participantes()).isZero();
                assertThat(deNovo.pesquisadores()).isZero();
                assertThat(deNovo.conflitos()).isEqualTo(1);
            }
            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo")).isEqualTo(total);
        } finally {
            ds.destroy();
        }
    }

    @Test
    @DisplayName("(c) O índice novo aceita a mesma conta em dois estudos e recusa a mesma conta duas vezes no mesmo estudo")
    void indiceDeCandidatosPorContaEEstudo() {
        SingleConnectionDataSource ds = new SingleConnectionDataSource(URL.formatted("vinculos_indice"), "sa", "", true);
        try {
            flyway(ds, "latest").migrate();
            JdbcTemplate jdbc = new JdbcTemplate(ds);
            UUID estudoA = estudo(jdbc, "Estudo A (T171)");
            UUID estudoB = estudo(jdbc, "Estudo B (T171)");
            UUID conta = conta(jdbc, "PARTICIPANTE", true);

            candidato(jdbc, estudoA, conta);
            candidato(jdbc, estudoB, conta);
            candidato(jdbc, estudoA, null);
            candidato(jdbc, estudoA, null);

            assertThat(contar(jdbc, "SELECT COUNT(*) FROM candidatos WHERE usuario_id = CAST(? AS UUID)",
                    conta.toString())).isEqualTo(2);
            assertThatThrownBy(() -> candidato(jdbc, estudoA, conta))
                    .isInstanceOf(DataIntegrityViolationException.class);
            // a FK da conta continua RESTRICT depois de recriada
            assertThatThrownBy(() -> jdbc.update("DELETE FROM usuarios WHERE id = CAST(? AS UUID)", conta.toString()))
                    .isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            ds.destroy();
        }
    }

    @Test
    @DisplayName("(d) Conta pesquisadora inativa não recebe vínculo; o banco recusa papel fora do CHECK e vínculo repetido")
    void contaInativaNaoRecebeVinculo() {
        SingleConnectionDataSource ds = new SingleConnectionDataSource(URL.formatted("vinculos_inativa"), "sa", "", true);
        try {
            flyway(ds, "7.30.1").migrate();
            JdbcTemplate jdbc = new JdbcTemplate(ds);
            UUID inativa = conta(jdbc, "PESQUISADOR", false);
            UUID estudo = estudo(jdbc, "Estudo C (T171)");

            flyway(ds, "latest").migrate();

            assertThat(contar(jdbc, "SELECT COUNT(*) FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID)",
                    inativa.toString())).isZero();
            assertThatThrownBy(() -> vinculo(jdbc, inativa, estudo, "COORDENADOR"))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> vinculo(jdbc, UUID.fromString(PESQUISADOR_SEED), estudo, "PESQUISADOR"))
                    .isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            ds.destroy();
        }
    }

    private static UUID conta(JdbcTemplate jdbc, String perfil, boolean ativo) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), ?, ?, ?, ?, ?)",
                id.toString(), "Conta T171 " + perfil, "t171-" + id + "@clinicalstudy.test", SENHA, perfil, ativo);
        return id;
    }

    private static UUID estudo(JdbcTemplate jdbc, String titulo) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, limite_participantes) "
                + "VALUES (CAST(? AS UUID), ?, 'Objetivo ficticio', CAST(? AS UUID), 10)", id.toString(), titulo,
                PESQUISADOR_SEED);
        return id;
    }

    private static UUID candidato(JdbcTemplate jdbc, UUID estudo, UUID conta) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, situacao, usuario_id) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, DATE '1990-01-01', "
                + "'INCLUIDO', CAST(? AS UUID))", id.toString(), estudo.toString(), "T171-" + id.toString().substring(0, 8),
                "Pessoa T171 " + id + " (Ficticia)", conta == null ? null : conta.toString());
        return id;
    }

    private static void incluir(JdbcTemplate jdbc, UUID candidato, UUID estudo) {
        jdbc.update("INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), CURRENT_DATE, CAST(? AS UUID))",
                UUID.randomUUID().toString(), candidato.toString(), estudo.toString(), PESQUISADOR_SEED);
    }

    private static void vinculo(JdbcTemplate jdbc, UUID conta, UUID estudo, String papel) {
        jdbc.update("INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_em) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), ?, CURRENT_TIMESTAMP)",
                UUID.randomUUID().toString(), conta.toString(), estudo.toString(), papel);
    }

    private static String papel(JdbcTemplate jdbc, String conta, UUID estudo) {
        return jdbc.queryForObject("SELECT papel FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID) "
                + "AND estudo_id = CAST(? AS UUID)", String.class, conta, estudo.toString());
    }
}
