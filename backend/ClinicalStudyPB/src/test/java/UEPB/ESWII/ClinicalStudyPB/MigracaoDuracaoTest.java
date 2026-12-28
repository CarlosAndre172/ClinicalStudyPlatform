package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import UEPB.ESWII.ClinicalStudyPB.support.CenarioVisitaAgendada;

/** T178: verifica a migration de duração em banco vazio e com os dados de demonstração da Sprint 4. */
class MigracaoDuracaoTest {

    private static final String VERSAO_DURACAO = "8.34.1";
    private static final List<String> TABELAS = List.of("visitas_planejadas", "visitas_agendadas");

    // Carga histórica da Release 2, sem o script de papéis por estudo (que depende da V8_33).
    private static final List<String> SCRIPTS_SPRINT4 = List.of(
            "R__dados_demonstracao.sql",
            "R__demo_19_visitas_agendadas.sql",
            "R__demo_20_desfechos.sql",
            "R__demo_21_resultados.sql",
            "R__demo_22_historico.sql",
            "R__demo_23_retiradas.sql",
            "R__demo_24_conta_participante.sql",
            "R__demo_26_solicitacoes.sql",
            "R__demo_28_pedidos_retirada.sql",
            "R__demo_29_release2_consolidada.sql");

    private static SingleConnectionDataSource novoBanco() {
        return new SingleConnectionDataSource("jdbc:h2:mem:duracao_" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE", "sa", "", true);
    }

    private static Flyway flyway(SingleConnectionDataSource banco, String versao) {
        return Flyway.configure().dataSource(banco).locations("classpath:db/migration").target(versao).load();
    }

    @Test
    @DisplayName("Em banco vazio, a migration mantém o DEFAULT 60 e rejeita valores fora dos limites")
    void bancoVazio() {
        SingleConnectionDataSource banco = novoBanco();
        try {
            assertThat(flyway(banco, VERSAO_DURACAO).migrate().success).isTrue();
            JdbcTemplate jdbc = new JdbcTemplate(banco);
            var ids = CenarioVisitaAgendada.criar(jdbc);
            UUID agendada = CenarioVisitaAgendada.inserirVisitaAgendada(jdbc, ids, ids.visita(),
                    "AGENDADA", null, null);

            assertThat(duracoes(jdbc, "visitas_planejadas")).isNotEmpty().containsOnly(60);
            assertThat(duracoes(jdbc, "visitas_agendadas")).isNotEmpty().containsOnly(60);
            verificarRestricoes(jdbc, "visitas_planejadas", ids.visita());
            verificarRestricoes(jdbc, "visitas_agendadas", agendada);
        } finally {
            banco.destroy();
        }
    }

    @Test
    @DisplayName("A migration preserva os registros da Sprint 4 e atribui 60 minutos a todas as visitas")
    void bancoPopulado() throws Exception {
        SingleConnectionDataSource banco = novoBanco();
        try {
            flyway(banco, "7.30.1").migrate();
            try (Connection conexao = banco.getConnection()) {
                for (String script : SCRIPTS_SPRINT4) {
                    ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/" + script));
                }
            }

            JdbcTemplate jdbc = new JdbcTemplate(banco);
            Map<String, List<Map<String, Object>>> antes = Map.of(
                    "visitas_planejadas", linhas(jdbc, "visitas_planejadas"),
                    "visitas_agendadas", linhas(jdbc, "visitas_agendadas"));

            assertThat(flyway(banco, VERSAO_DURACAO).migrate().success).isTrue();

            for (String tabela : TABELAS) {
                assertThat(antes.get(tabela)).isNotEmpty();
                List<Map<String, Object>> depois = linhas(jdbc, tabela);
                assertThat(depois).hasSameSizeAs(antes.get(tabela));
                assertThat(duracoes(jdbc, tabela)).containsOnly(60);

                // Compara as colunas originais, incluindo ids, horários, situação e auditoria.
                depois.forEach(linha -> linha.remove("duracao_minutos"));
                assertThat(depois).isEqualTo(antes.get(tabela));
                UUID id = (UUID) antes.get(tabela).getFirst().get("id");
                verificarRestricoes(jdbc, tabela, id);
            }
        } finally {
            banco.destroy();
        }
    }

    private static List<Map<String, Object>> linhas(JdbcTemplate jdbc, String tabela) {
        return jdbc.queryForList("SELECT * FROM " + tabela + " ORDER BY id");
    }

    private static List<Integer> duracoes(JdbcTemplate jdbc, String tabela) {
        return jdbc.queryForList("SELECT duracao_minutos FROM " + tabela, Integer.class);
    }

    private static void verificarRestricoes(JdbcTemplate jdbc, String tabela, UUID id) {
        String sql = "UPDATE " + tabela + " SET duracao_minutos = ? WHERE id = CAST(? AS UUID)";
        assertThatThrownBy(() -> jdbc.update(sql, 0, id.toString()))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(sql, 1441, id.toString()))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(sql, null, id.toString()))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(jdbc.update(sql, 1, id.toString())).isEqualTo(1);
        assertThat(jdbc.update(sql, 1440, id.toString())).isEqualTo(1);
    }
}
