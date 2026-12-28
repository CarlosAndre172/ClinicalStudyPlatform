package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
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

    /** Banco de teste isolado: H2 exclusivo ou schema temporário no PostgreSQL do CI. */
    private record BancoMigracao(DataSource dataSource, String esquema) implements AutoCloseable {

        String tipo() {
            return esquema == null ? "H2" : "PostgreSQL";
        }

        @Override
        public void close() {
            if (dataSource instanceof SingleConnectionDataSource h2) {
                h2.destroy();
            } else {
                // Remove somente o schema exclusivo criado pelo teste, nunca o schema public.
                new JdbcTemplate(dataSource).execute("DROP SCHEMA " + esquema + " CASCADE");
            }
        }
    }

    private static BancoMigracao novoBanco() {
        String url = System.getenv("SPRING_DATASOURCE_URL");
        if (url != null && url.startsWith("jdbc:postgresql:")) {
            String esquema = "t178_" + UUID.randomUUID().toString().replace("-", "");
            DriverManagerDataSource banco = new DriverManagerDataSource(url,
                    System.getenv("SPRING_DATASOURCE_USERNAME"), System.getenv("SPRING_DATASOURCE_PASSWORD"));
            new JdbcTemplate(banco).execute("CREATE SCHEMA " + esquema);
            banco.setSchema(esquema);
            return new BancoMigracao(banco, esquema);
        }

        return new BancoMigracao(new SingleConnectionDataSource("jdbc:h2:mem:duracao_" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE", "sa", "", true), null);
    }

    private static Flyway flyway(BancoMigracao banco, String versao) {
        var configuracao = Flyway.configure().dataSource(banco.dataSource())
                .locations("classpath:db/migration").target(versao);
        if (banco.esquema() != null) {
            configuracao.schemas(banco.esquema()).defaultSchema(banco.esquema());
        }
        return configuracao.load();
    }

    @Test
    @DisplayName("Em banco vazio, a migration mantém o DEFAULT 60 e rejeita valores fora dos limites")
    void bancoVazio() {
        try (BancoMigracao banco = novoBanco()) {
            assertThat(flyway(banco, VERSAO_DURACAO).migrate().success).isTrue();
            JdbcTemplate jdbc = new JdbcTemplate(banco.dataSource());
            var ids = CenarioVisitaAgendada.criar(jdbc);
            UUID agendada = CenarioVisitaAgendada.inserirVisitaAgendada(jdbc, ids, ids.visita(),
                    "AGENDADA", null, null);

            assertThat(duracoes(jdbc, "visitas_planejadas")).isNotEmpty().containsOnly(60);
            assertThat(duracoes(jdbc, "visitas_agendadas")).isNotEmpty().containsOnly(60);
            verificarRestricoes(jdbc, "visitas_planejadas", ids.visita());
            verificarRestricoes(jdbc, "visitas_agendadas", agendada);
        }
    }

    @Test
    @DisplayName("A migration preserva os registros da Sprint 4 e atribui 60 minutos a todas as visitas")
    void bancoPopulado() throws Exception {
        try (BancoMigracao banco = novoBanco()) {
            flyway(banco, "7.30.1").migrate();
            try (Connection conexao = banco.dataSource().getConnection()) {
                for (String script : SCRIPTS_SPRINT4) {
                    ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/" + script));
                }
            }

            JdbcTemplate jdbc = new JdbcTemplate(banco.dataSource());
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
                System.out.printf("T178 [%s] %s: antes=%d, depois=%d; dados preservados e duração inicial de 60 minutos.%n",
                        banco.tipo(), tabela, antes.get(tabela).size(), depois.size());
            }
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
