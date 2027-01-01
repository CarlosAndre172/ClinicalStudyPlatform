package UEPB.ESWII.ClinicalStudyPB.support;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.sql.DataSource;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import UEPB.ESWII.ClinicalStudyPB.security.Operacao;

/**
 * T176 (Sprint 5, PBI-33, RF31): cenário de isolamento entre estudos sobre os dados de demonstração (RQ-T176-01).
 * <ul>
 *   <li>Estudo <b>A</b> = 2601 (Sprint 4, solicitações) e Estudo <b>B</b> = 1901 (Sprint 3, visitas e resultados);</li>
 *   <li><b>P</b>: conta de perfil PESQUISADOR, vínculo PESQUISADOR no A e PARTICIPANTE no B, dona da participação
 *       {@link #PARTICIPACAO_P} do B (3 visitas agendadas e 1 resultado no seed);</li>
 *   <li><b>Q</b>: o {@code participante@} do seed, participante do B (participação {@link #PARTICIPACAO_Q});</li>
 *   <li><b>R</b>: pesquisador só do B;</li>
 *   <li>o coordenador do seed, que é global.</li>
 * </ul>
 * Para cada estudo, {@link #recursosDe} escolhe um recurso de cada tipo (candidato, participação, visita prevista,
 * visita agendada, atividade, critério, solicitação), e {@link #catalogo()} lista os endpoints da T173 com esses
 * marcadores no caminho. Os dados ficam na transação do teste e somem no fim dela.
 */
public final class CenarioPapeisPorEstudo {

    public static final String ESTUDO_A = "d7300000-0000-4000-8000-000000002601";
    public static final String ESTUDO_B = "d6300000-0000-4000-8000-000000001901";
    public static final String PARTICIPACAO_P = "d6300000-0000-4000-8000-000000002021";
    public static final String PARTICIPACAO_Q = "d6300000-0000-4000-8000-000000001921";
    public static final String EMAIL_R = "pesquisador.so.b.t176@clinicalstudy.test";
    public static final String SENHA = "senha-isolamento-t176";

    /** Todos os dados de demonstração, na ordem do Flyway (a mesma do perfil demo). */
    public static final List<String> SCRIPTS = List.of("R__dados_demonstracao.sql",
            "R__demo_19_visitas_agendadas.sql", "R__demo_20_desfechos.sql", "R__demo_21_resultados.sql",
            "R__demo_22_historico.sql", "R__demo_23_retiradas.sql", "R__demo_24_conta_participante.sql",
            "R__demo_26_solicitacoes.sql", "R__demo_28_pedidos_retirada.sql", "R__demo_29_release2_consolidada.sql",
            "R__demo_33_papeis_por_estudo.sql");

    private CenarioPapeisPorEstudo() {
    }

    /** Um recurso de cada tipo do estudo, para trocar os marcadores dos caminhos do catálogo. */
    public record Recursos(String estudo, String candidato, String participacao, String prevista, String agendada,
            String acao, String criterio, String solicitacao) {

        public String resolver(String modelo) {
            return modelo.replace("{estudo}", estudo).replace("{candidato}", candidato)
                    .replace("{participacao}", participacao).replace("{prevista}", prevista)
                    .replace("{agendada}", agendada).replace("{acao}", acao).replace("{criterio}", criterio)
                    .replace("{solicitacao}", solicitacao);
        }
    }

    /** Ids das contas criadas e os recursos dos dois estudos. */
    public record Cenario(UUID p, UUID r, Recursos a, Recursos b) {
    }

    /** Um endpoint da lista da T173, com marcadores no caminho e um corpo válido para a validação do DTO. */
    public record Caso(String metodo, String url, String corpo, Operacao operacao) {
        public boolean escrita() {
            return !"GET".equals(metodo);
        }

        @Override
        public String toString() {
            return metodo + " " + url.replaceAll("\\{[a-z]+\\}", "{id}") + " -> " + operacao;
        }
    }

    /** Carrega os dados de demonstração na conexão da transação do teste (desfeitos no fim dela). */
    public static void carregarDemo(DataSource dataSource) {
        Connection conexao = DataSourceUtils.getConnection(dataSource);
        for (String script : SCRIPTS) {
            ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/" + script));
        }
    }

    public static Cenario montar(JdbcTemplate jdbc, DataSource dataSource) {
        carregarDemo(dataSource);
        UUID p = conta(jdbc, TokenDeTeste.DOIS_PAPEIS, "Pessoa de dois papeis T176 (Ficticia)");
        UUID r = conta(jdbc, EMAIL_R, "Pesquisador so do B T176 (Ficticio)");
        jdbc.update("UPDATE candidatos SET usuario_id = CAST(? AS UUID) WHERE id = (SELECT candidato_id FROM "
                + "participacoes WHERE id = CAST(? AS UUID))", p.toString(), PARTICIPACAO_P);
        CenarioRecrutamento.comVinculo(jdbc, p, UUID.fromString(ESTUDO_A), "PESQUISADOR");
        CenarioRecrutamento.comVinculo(jdbc, p, UUID.fromString(ESTUDO_B), "PARTICIPANTE");
        CenarioRecrutamento.comVinculo(jdbc, r, UUID.fromString(ESTUDO_B), "PESQUISADOR");
        // O B (1901) não tem solicitação no seed: um pedido de reagendamento de Q, para os endpoints de solicitação
        jdbc.update("INSERT INTO solicitacoes_participante (id, participacao_id, tipo, visita_agendada_id, motivo, "
                + "situacao, criado_em, versao) SELECT CAST(? AS UUID), va.participacao_id, 'REAGENDAMENTO', va.id, "
                + "'Pedido ficticio T176', 'PENDENTE', CURRENT_TIMESTAMP, 0 FROM visitas_agendadas va "
                + "WHERE va.participacao_id = CAST(? AS UUID) ORDER BY va.id LIMIT 1",
                UUID.randomUUID().toString(), PARTICIPACAO_Q);
        return new Cenario(p, r, recursosDe(jdbc, ESTUDO_A), recursosDe(jdbc, ESTUDO_B));
    }

    /** A visita agendada é a primeira (por id) cuja visita prevista tem atividade; os demais recursos saem dela. */
    public static Recursos recursosDe(JdbcTemplate jdbc, String estudo) {
        var visita = jdbc.queryForMap("SELECT CAST(va.id AS VARCHAR) AS agendada, CAST(va.participacao_id AS VARCHAR) "
                + "AS participacao, CAST(va.visita_planejada_id AS VARCHAR) AS prevista, CAST(p.candidato_id AS VARCHAR) "
                + "AS candidato FROM visitas_agendadas va JOIN participacoes p ON p.id = va.participacao_id "
                + "WHERE p.estudo_id = CAST(? AS UUID) AND EXISTS (SELECT 1 FROM acoes a "
                + "WHERE a.visita_id = va.visita_planejada_id) ORDER BY va.id LIMIT 1", estudo);
        String prevista = (String) visita.get("prevista");
        return new Recursos(estudo, (String) visita.get("candidato"), (String) visita.get("participacao"), prevista,
                (String) visita.get("agendada"),
                um(jdbc, "SELECT CAST(id AS VARCHAR) FROM acoes WHERE visita_id = CAST(? AS UUID) ORDER BY id", prevista),
                um(jdbc, "SELECT CAST(id AS VARCHAR) FROM criterios WHERE estudo_id = CAST(? AS UUID) ORDER BY id",
                        estudo),
                um(jdbc, "SELECT CAST(s.id AS VARCHAR) FROM solicitacoes_participante s JOIN participacoes p "
                        + "ON p.id = s.participacao_id WHERE p.estudo_id = CAST(? AS UUID) ORDER BY s.id", estudo));
    }

    /**
     * Os endpoints da T173 (os mesmos do {@code AutorizacaoNosEndpointsTest}, que confere a igualdade), agrupados pela
     * operação que a camada 2 exige.
     */
    public static List<Caso> catalogo() {
        String futuro = LocalDate.now().plusDays(400) + "T10:00";
        String hoje = LocalDate.now().toString();
        String estudo = "{\"titulo\":\"Estudo alterado T176\",\"objetivo\":\"Objetivo ficticio.\","
                + "\"responsavelId\":\"" + CenarioRecrutamento.PESQUISADOR_ID + "\",\"limiteParticipantes\":6,"
                + "\"status\":\"EXECUCAO\"}";
        String criterio = "{\"tipo\":\"EXCLUSAO\",\"titulo\":\"Criterio T176\",\"descricao\":\"Descricao ficticia\"}";
        String visita = "{\"nome\":\"Visita T176\",\"diaPrevisto\":400,\"tolerancia\":2,\"duracaoMinutos\":60}";
        String acao = "{\"nome\":\"Acao T176\",\"categoria\":\"OUTROS\"}";
        String candidato = "{\"nomeFicticio\":\"Pessoa T176 (Ficticia)\",\"dataNascimento\":\"1990-01-01\"}";
        List<Caso> c = new ArrayList<>();
        for (String url : List.of("/api/estudos/{estudo}", "/api/estudos/{estudo}/agenda",
                "/api/estudos/{estudo}/agenda/participantes", "/api/estudos/{estudo}/candidatos",
                "/api/estudos/{estudo}/criterios", "/api/estudos/{estudo}/historico-status",
                "/api/estudos/{estudo}/painel", "/api/estudos/{estudo}/participantes",
                "/api/estudos/{estudo}/participantes/vagas", "/api/estudos/{estudo}/relatorio",
                "/api/estudos/{estudo}/relatorio/recrutamento.csv", "/api/estudos/{estudo}/relatorio/acompanhamento.csv",
                "/api/estudos/{estudo}/solicitacoes", "/api/estudos/{estudo}/solicitacoes/pendentes",
                "/api/estudos/{estudo}/visitas", "/api/candidatos/{candidato}", "/api/candidatos/{candidato}/avaliacoes",
                "/api/candidatos/{candidato}/consentimento", "/api/participacoes/{participacao}/visitas",
                "/api/participacoes/{participacao}/conta", "/api/participacoes/{participacao}/historico",
                "/api/participacoes/{participacao}/retirada", "/api/visitas-agendadas/{agendada}",
                "/api/visitas-agendadas/{agendada}/resultados")) {
            c.add(new Caso("GET", url, null, Operacao.LER));
        }
        Operacao plan = Operacao.ESCREVER_PLANEJAMENTO;
        c.add(new Caso("PUT", "/api/estudos/{estudo}", estudo, plan));
        c.add(new Caso("DELETE", "/api/estudos/{estudo}", null, plan));
        c.add(new Caso("POST", "/api/estudos/{estudo}/transicoes", "{\"destino\":\"ENCERRADO\"}", plan));
        c.add(new Caso("POST", "/api/estudos/{estudo}/criterios", criterio, plan));
        c.add(new Caso("PUT", "/api/estudos/{estudo}/criterios/{criterio}", criterio, plan));
        c.add(new Caso("DELETE", "/api/estudos/{estudo}/criterios/{criterio}", null, plan));
        c.add(new Caso("POST", "/api/estudos/{estudo}/visitas", visita, plan));
        c.add(new Caso("PUT", "/api/estudos/{estudo}/visitas/{prevista}", visita, plan));
        c.add(new Caso("DELETE", "/api/estudos/{estudo}/visitas/{prevista}", null, plan));
        c.add(new Caso("POST", "/api/visitas/{prevista}/acoes", acao, plan));
        c.add(new Caso("PUT", "/api/visitas/{prevista}/acoes/{acao}", acao, plan));
        c.add(new Caso("DELETE", "/api/visitas/{prevista}/acoes/{acao}", null, plan));
        c.add(new Caso("PUT", "/api/visitas-agendadas/{agendada}/resultados/{acao}", "{\"valor\":\"1\"}",
                Operacao.ESCREVER_RESULTADOS));
        Operacao rec = Operacao.ESCREVER_RECRUTAMENTO;
        c.add(new Caso("POST", "/api/estudos/{estudo}/candidatos", candidato, rec));
        c.add(new Caso("POST", "/api/estudos/{estudo}/participantes", "{\"candidatoId\":\"{candidato}\"}", rec));
        c.add(new Caso("PUT", "/api/candidatos/{candidato}", candidato, rec));
        c.add(new Caso("POST", "/api/candidatos/{candidato}/avaliacoes", "{\"respostas\":[]}", rec));
        c.add(new Caso("POST", "/api/candidatos/{candidato}/consentimento", null, rec));
        c.add(new Caso("POST", "/api/participacoes/{participacao}/visitas-agendadas",
                "{\"visitaPlanejadaId\":\"{prevista}\",\"dataHora\":\"" + futuro + "\"}", rec));
        c.add(new Caso("PUT", "/api/participacoes/{participacao}/conta",
                "{\"usuarioId\":\"44444444-4444-4444-8444-444444444444\"}", rec));
        c.add(new Caso("POST", "/api/participacoes/{participacao}/retirada",
                "{\"motivo\":\"Mudanca de cidade\",\"solicitante\":\"PARTICIPANTE\",\"dataRetirada\":\"" + hoje + "\"}",
                rec));
        c.add(new Caso("PUT", "/api/visitas-agendadas/{agendada}", "{\"dataHora\":\"" + futuro + "\"}", rec));
        c.add(new Caso("POST", "/api/visitas-agendadas/{agendada}/desfecho", "{\"tipo\":\"AUSENTE\"}", rec));
        c.add(new Caso("POST", "/api/solicitacoes/{solicitacao}/atendimento", "{\"dataHora\":\"" + futuro + "\"}", rec));
        c.add(new Caso("POST", "/api/solicitacoes/{solicitacao}/recusa", "{\"resposta\":\"Sem horario\"}", rec));
        c.add(new Caso("POST", "/api/solicitacoes/{solicitacao}/retirada",
                "{\"motivo\":\"Mudanca de cidade\",\"dataRetirada\":\"" + hoje + "\"}", rec));
        return c;
    }

    private static UUID conta(JdbcTemplate jdbc, String email, String nome) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), ?, ?, ?, "
                + "'PESQUISADOR', TRUE)", id.toString(), nome, email, new BCryptPasswordEncoder().encode(SENHA));
        return id;
    }

    private static String um(JdbcTemplate jdbc, String sql, String parametro) {
        return jdbc.queryForList(sql, String.class, parametro).get(0);
    }
}
