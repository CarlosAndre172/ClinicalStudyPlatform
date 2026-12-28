package UEPB.ESWII.ClinicalStudyPB;

import static UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento.enviar;
import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.repository.VinculoEstudoRepository;
import UEPB.ESWII.ClinicalStudyPB.security.Operacao;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

/**
 * T173 (Sprint 5, PBI-33, RF31): cada endpoint de estudo, de participação, de candidato, de visita, de resultado e de
 * solicitação passa pela camada 2 (vínculo no estudo) depois da camada 1 (perfil). Para cada um, sobre os dados de
 * demonstração (estudos 1901 e 2601, com o vínculo PESQUISADOR do {@code pesquisador@} pelo {@code R__demo_33}):
 * <ul>
 *   <li>(a) a conta com permissão passa pelas duas camadas (nem 403 nem o 404 do estudo);</li>
 *   <li>(b) pesquisador sem vínculo recebe 404 com a mensagem de estudo inexistente (leitura, planejamento e
 *       resultados; na escrita de recrutamento a camada 1 responde 403 antes);</li>
 *   <li>(c) papel errado para a operação recebe 403.</li>
 * </ul>
 * Os corpos são válidos para a validação do DTO, que roda antes do {@code @PreAuthorize}. Cada caso roda na sua
 * transação, desfeita no fim. A bateria completa, no PostgreSQL, é a T176.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutorizacaoNosEndpointsTest {

    private static final String E1901 = "d6300000-0000-4000-8000-000000001901";
    private static final String E2601 = "d7300000-0000-4000-8000-000000002601";
    private static final String CANDIDATO = "d6300000-0000-4000-8000-000000001911";
    private static final String PARTICIPACAO = "d6300000-0000-4000-8000-000000001921";
    private static final String VISITA_PREVISTA = "d6300000-0000-4000-8000-000000001931";
    private static final String VISITA_AGENDADA = "d6300000-0000-4000-8000-000000001981";
    private static final String ACAO = "d6300000-0000-4000-8000-000000001941";
    private static final String SENHA = "senha-sem-vinculo-t173";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private VinculoEstudoRepository vinculos;

    private String pesquisador;
    private String coordenador;
    private String participante;
    private String semVinculo;

    record Caso(String metodo, String url, String corpo, Operacao operacao, String estudo) {
        @Override
        public String toString() {
            return metodo + " " + url.replaceAll("[0-9a-f]{8}-[0-9a-f-]{27}", "{id}") + " -> " + operacao;
        }
    }

    @BeforeEach
    void preparar() throws Exception {
        Connection conexao = DataSourceUtils.getConnection(dataSource);
        for (String script : List.of("R__dados_demonstracao.sql", "R__demo_19_visitas_agendadas.sql",
                "R__demo_26_solicitacoes.sql", "R__demo_33_papeis_por_estudo.sql")) {
            ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/" + script));
        }
        pesquisador = TokenDeTeste.bearer(mvc, TokenDeTeste.PESQUISADOR);
        coordenador = TokenDeTeste.bearer(mvc, TokenDeTeste.COORDENADOR);
        participante = TokenDeTeste.bearer(mvc, TokenDeTeste.PARTICIPANTE);
        String email = "sem.vinculo.t173@clinicalstudy.test";
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), "
                + "'Pesquisador sem vinculo (Ficticio)', ?, ?, 'PESQUISADOR', TRUE)", UUID.randomUUID().toString(), email,
                new BCryptPasswordEncoder().encode(SENHA));
        semVinculo = TokenDeTeste.bearer(mvc, email, SENHA);
    }

    static Stream<Caso> casos() {
        String amanha = LocalDate.now().plusDays(400) + "T10:00";
        String hoje = LocalDate.now().toString();
        String estudo = "{\"titulo\":\"Demo - Acompanhamento de participantes\",\"objetivo\":\"Objetivo ficticio.\","
                + "\"responsavelId\":\"" + CenarioRecrutamento.PESQUISADOR_ID + "\",\"limiteParticipantes\":6,"
                + "\"status\":\"EXECUCAO\"}";
        List<Caso> c = new ArrayList<>();
        // LER
        for (String url : List.of("/api/estudos/" + E1901, "/api/estudos/" + E1901 + "/agenda",
                "/api/estudos/" + E1901 + "/agenda/participantes", "/api/estudos/" + E1901 + "/candidatos",
                "/api/estudos/" + E1901 + "/criterios", "/api/estudos/" + E1901 + "/historico-status",
                "/api/estudos/" + E1901 + "/painel", "/api/estudos/" + E1901 + "/participantes",
                "/api/estudos/" + E1901 + "/participantes/vagas", "/api/estudos/" + E1901 + "/relatorio",
                "/api/estudos/" + E1901 + "/relatorio/recrutamento.csv",
                "/api/estudos/" + E1901 + "/relatorio/acompanhamento.csv", "/api/estudos/" + E1901 + "/solicitacoes",
                "/api/estudos/" + E1901 + "/solicitacoes/pendentes", "/api/estudos/" + E1901 + "/visitas",
                "/api/candidatos/" + CANDIDATO, "/api/candidatos/" + CANDIDATO + "/avaliacoes",
                "/api/candidatos/" + CANDIDATO + "/consentimento", "/api/participacoes/" + PARTICIPACAO + "/visitas",
                "/api/participacoes/" + PARTICIPACAO + "/conta", "/api/participacoes/" + PARTICIPACAO + "/historico",
                "/api/participacoes/" + PARTICIPACAO + "/retirada", "/api/visitas-agendadas/" + VISITA_AGENDADA,
                "/api/visitas-agendadas/" + VISITA_AGENDADA + "/resultados")) {
            c.add(new Caso("GET", url, null, Operacao.LER, E1901));
        }
        // ESCREVER_PLANEJAMENTO
        String criterio = "{\"tipo\":\"EXCLUSAO\",\"titulo\":\"Criterio T173\",\"descricao\":\"Descricao ficticia\"}";
        String visita = "{\"nome\":\"Visita T173\",\"diaPrevisto\":400,\"tolerancia\":2,\"duracaoMinutos\":60}";
        String acao = "{\"nome\":\"Acao T173\",\"categoria\":\"OUTROS\"}";
        c.add(new Caso("PUT", "/api/estudos/" + E1901, estudo, Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("DELETE", "/api/estudos/" + E1901, null, Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("POST", "/api/estudos/" + E1901 + "/transicoes", "{\"destino\":\"ENCERRADO\"}",
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("POST", "/api/estudos/" + E1901 + "/criterios", criterio, Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("PUT", "/api/estudos/" + E1901 + "/criterios/{criterio}", criterio,
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("DELETE", "/api/estudos/" + E1901 + "/criterios/{criterio}", null,
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("POST", "/api/estudos/" + E1901 + "/visitas", visita, Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("PUT", "/api/estudos/" + E1901 + "/visitas/" + VISITA_PREVISTA, visita,
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("DELETE", "/api/estudos/" + E1901 + "/visitas/" + VISITA_PREVISTA, null,
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("POST", "/api/visitas/" + VISITA_PREVISTA + "/acoes", acao, Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("PUT", "/api/visitas/" + VISITA_PREVISTA + "/acoes/" + ACAO, acao,
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        c.add(new Caso("DELETE", "/api/visitas/" + VISITA_PREVISTA + "/acoes/" + ACAO, null,
                Operacao.ESCREVER_PLANEJAMENTO, E1901));
        // ESCREVER_RESULTADOS
        c.add(new Caso("PUT", "/api/visitas-agendadas/" + VISITA_AGENDADA + "/resultados/" + ACAO, "{\"valor\":\"1\"}",
                Operacao.ESCREVER_RESULTADOS, E1901));
        // ESCREVER_RECRUTAMENTO
        String candidato = "{\"nomeFicticio\":\"Pessoa T173 (Ficticia)\",\"dataNascimento\":\"1990-01-01\"}";
        c.add(new Caso("POST", "/api/estudos/" + E1901 + "/candidatos", candidato, Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/estudos/" + E1901 + "/participantes", "{\"candidatoId\":\"" + CANDIDATO + "\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("PUT", "/api/candidatos/" + CANDIDATO, candidato, Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/candidatos/" + CANDIDATO + "/avaliacoes", "{\"respostas\":[]}",
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/candidatos/" + CANDIDATO + "/consentimento", null,
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/participacoes/" + PARTICIPACAO + "/visitas-agendadas",
                "{\"visitaPlanejadaId\":\"" + VISITA_PREVISTA + "\",\"dataHora\":\"" + amanha + "\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("PUT", "/api/participacoes/" + PARTICIPACAO + "/conta",
                "{\"usuarioId\":\"44444444-4444-4444-8444-444444444444\"}", Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/participacoes/" + PARTICIPACAO + "/retirada",
                "{\"motivo\":\"Mudanca de cidade\",\"solicitante\":\"PARTICIPANTE\",\"dataRetirada\":\"" + hoje + "\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("PUT", "/api/visitas-agendadas/" + VISITA_AGENDADA, "{\"dataHora\":\"" + amanha + "\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/visitas-agendadas/" + VISITA_AGENDADA + "/desfecho", "{\"tipo\":\"AUSENTE\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E1901));
        c.add(new Caso("POST", "/api/solicitacoes/{solicitacao}/atendimento", "{\"dataHora\":\"" + amanha + "\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E2601));
        c.add(new Caso("POST", "/api/solicitacoes/{solicitacao}/recusa", "{\"resposta\":\"Sem horario\"}",
                Operacao.ESCREVER_RECRUTAMENTO, E2601));
        c.add(new Caso("POST", "/api/solicitacoes/{solicitacao}/retirada",
                "{\"motivo\":\"Mudanca de cidade\",\"dataRetirada\":\"" + hoje + "\"}", Operacao.ESCREVER_RECRUTAMENTO,
                E2601));
        return c.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casos")
    @DisplayName("(a) com permissão passa; (b) pesquisador sem vínculo recebe 404; (c) papel errado recebe 403")
    void cadaEndpoint(Caso caso) throws Exception {
        String url = caso.url().replace("{criterio}", criterioDe(E1901)).replace("{solicitacao}", solicitacaoDe(E2601));
        boolean recrutamento = caso.operacao() == Operacao.ESCREVER_RECRUTAMENTO;
        String autorizado = recrutamento ? coordenador : pesquisador;
        String errado = switch (caso.operacao()) {
            case LER -> participante;
            case ESCREVER_RECRUTAMENTO -> pesquisador;
            default -> coordenador;
        };

        // (c) papel errado: 403 (camada 1 ou 2), antes de qualquer leitura de dado
        MvcResult resposta = enviar(mvc, caso.metodo(), url, errado, caso.corpo()).andReturn();
        assertThat(resposta.getResponse().getStatus()).as("papel errado em %s", caso).isEqualTo(403);

        // (b) pesquisador sem vínculo
        resposta = enviar(mvc, caso.metodo(), url, semVinculo, caso.corpo()).andReturn();
        if (recrutamento) {
            assertThat(resposta.getResponse().getStatus()).as("sem vínculo em %s", caso).isEqualTo(403);
        } else {
            assertThat(resposta.getResponse().getStatus()).as("sem vínculo em %s", caso).isEqualTo(404);
            assertThat((String) JsonPath.read(resposta.getResponse().getContentAsString(), "$.mensagem"))
                    .isEqualTo("Estudo não encontrado: " + caso.estudo());
        }

        // (a) com permissão: passa pelas duas camadas (o resultado depois depende da regra de negócio)
        resposta = enviar(mvc, caso.metodo(), url, autorizado, caso.corpo()).andReturn();
        int status = resposta.getResponse().getStatus();
        assertThat(status).as("com permissão em %s: %s", caso, resposta.getResponse().getContentAsString())
                .isNotEqualTo(403);
        if (status == 404) {
            assertThat(resposta.getResponse().getContentAsString()).doesNotContain("Estudo não encontrado");
        }
    }

    @Test
    @DisplayName("Listagens: GET /api/estudos e /api/paineis/estudos só trazem o que a conta lê; o coordenador vê todos")
    void listagensFiltradas() throws Exception {
        String novo = criarEstudoSemVinculoDoPesquisadorDoSeed();

        List<String> doPesquisador = JsonPath.read(enviar(mvc, "GET", "/api/estudos", pesquisador, null)
                .andReturn().getResponse().getContentAsString(), "$[*].id");
        List<String> doCoordenador = JsonPath.read(enviar(mvc, "GET", "/api/estudos", coordenador, null)
                .andReturn().getResponse().getContentAsString(), "$[*].id");
        List<String> semNada = JsonPath.read(enviar(mvc, "GET", "/api/estudos", semVinculo, null)
                .andReturn().getResponse().getContentAsString(), "$[*].id");
        assertThat(doPesquisador).contains(E1901, E2601).doesNotContain(novo);
        assertThat(doCoordenador).contains(E1901, E2601, novo);
        assertThat(semNada).isEmpty();

        List<String> painelPesquisador = JsonPath.read(enviar(mvc, "GET", "/api/paineis/estudos", pesquisador, null)
                .andReturn().getResponse().getContentAsString(), "$[*].estudoId");
        List<String> painelSemNada = JsonPath.read(enviar(mvc, "GET", "/api/paineis/estudos", semVinculo, null)
                .andReturn().getResponse().getContentAsString(), "$[*].estudoId");
        assertThat(painelPesquisador).contains(E1901).doesNotContain(novo);
        assertThat(painelSemNada).isEmpty();
    }

    @Test
    @DisplayName("Ajuste 8: o estudo novo cria o vínculo do responsável; trocar o responsável mantém o do antigo; excluir remove")
    void vinculoDoResponsavel() throws Exception {
        String corpo = "{\"titulo\":\"Estudo T173\",\"objetivo\":\"Objetivo ficticio.\",\"responsavelId\":\""
                + CenarioRecrutamento.PESQUISADOR_ID + "\",\"limiteParticipantes\":5,\"status\":\"PLANEJAMENTO\"}";
        String id = JsonPath.read(enviar(mvc, "POST", "/api/estudos", pesquisador, corpo)
                .andReturn().getResponse().getContentAsString(), "$.id");
        assertThat(papel(CenarioRecrutamento.PESQUISADOR_ID, id)).isEqualTo("PESQUISADOR");
        assertThat(enviar(mvc, "GET", "/api/estudos/" + id, pesquisador, null).andReturn().getResponse().getStatus())
                .isEqualTo(200);

        String outro = jdbc.queryForObject("SELECT CAST(id AS VARCHAR) FROM usuarios WHERE email = "
                + "'demo.pesquisador@clinicalstudy.test'", String.class);
        MvcResult troca = enviar(mvc, "PUT", "/api/estudos/" + id, pesquisador,
                corpo.replace(CenarioRecrutamento.PESQUISADOR_ID, outro)).andReturn();
        assertThat(troca.getResponse().getStatus()).as(troca.getResponse().getContentAsString()).isEqualTo(200);
        assertThat(papel(outro, id)).isEqualTo("PESQUISADOR");
        assertThat(papel(CenarioRecrutamento.PESQUISADOR_ID, id)).isEqualTo("PESQUISADOR");

        assertThat(enviar(mvc, "DELETE", "/api/estudos/" + id, pesquisador, null).andReturn().getResponse().getStatus())
                .isEqualTo(204);
        assertThat(vinculos.findByEstudoId(UUID.fromString(id))).isEmpty();
    }

    @Test
    @DisplayName("RQ-T173-08: conta de dois papéis vê em /api/me só a participação dela no B e não lê o B pela API de estudos")
    void contaComDoisPapeis() throws Exception {
        String email = "dois.papeis.t173@clinicalstudy.test";
        UUID conta = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), "
                + "'Dois papeis T173 (Ficticio)', ?, ?, 'PESQUISADOR', TRUE)", conta.toString(), email,
                new BCryptPasswordEncoder().encode(SENHA));
        // A = 1901 (pesquisadora); B = 2601 (participante: um incluído sem conta passa a ser dela)
        String candidatoB = jdbc.queryForObject("SELECT CAST(c.id AS VARCHAR) FROM candidatos c JOIN participacoes p "
                + "ON p.candidato_id = c.id WHERE c.estudo_id = CAST(? AS UUID) AND c.usuario_id IS NULL "
                + "ORDER BY c.codigo LIMIT 1", String.class, E2601);
        jdbc.update("UPDATE candidatos SET usuario_id = CAST(? AS UUID) WHERE id = CAST(? AS UUID)", conta.toString(),
                candidatoB);
        CenarioRecrutamento.comVinculo(jdbc, conta, UUID.fromString(E1901), "PESQUISADOR");
        CenarioRecrutamento.comVinculo(jdbc, conta, UUID.fromString(E2601), "PARTICIPANTE");
        String token = TokenDeTeste.bearer(mvc, email, SENHA);

        assertThat(enviar(mvc, "GET", "/api/estudos/" + E1901, token, null).andReturn().getResponse().getStatus())
                .isEqualTo(200);
        assertThat(enviar(mvc, "GET", "/api/estudos/" + E2601, token, null).andReturn().getResponse().getStatus())
                .isEqualTo(404);
        List<Map<String, Object>> meus = JsonPath.read(enviar(mvc, "GET", "/api/me/estudos", token, null)
                .andReturn().getResponse().getContentAsString(), "$");
        assertThat(meus).hasSize(1);
        assertThat(meus.get(0).get("estudoId")).isEqualTo(E2601);
        assertThat(enviar(mvc, "GET", "/api/me/estudos/" + E1901, token, null).andReturn().getResponse().getStatus())
                .isEqualTo(404);
    }

    private String criarEstudoSemVinculoDoPesquisadorDoSeed() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, limite_participantes) "
                + "SELECT CAST(? AS UUID), 'Estudo de outro pesquisador (T173)', 'Objetivo ficticio.', id, 5 "
                + "FROM usuarios WHERE email = 'demo.pesquisador@clinicalstudy.test'", id.toString());
        CenarioRecrutamento.comVinculoDoResponsavel(jdbc, id);
        return id.toString();
    }

    private String criterioDe(String estudo) {
        return jdbc.queryForObject("SELECT CAST(id AS VARCHAR) FROM criterios WHERE estudo_id = CAST(? AS UUID) "
                + "ORDER BY id LIMIT 1", String.class, estudo);
    }

    private String solicitacaoDe(String estudo) {
        return jdbc.queryForObject("SELECT CAST(s.id AS VARCHAR) FROM solicitacoes_participante s JOIN participacoes p "
                + "ON p.id = s.participacao_id WHERE p.estudo_id = CAST(? AS UUID) ORDER BY s.id LIMIT 1", String.class,
                estudo);
    }

    /** Pelo repositório (JPQL), para o Hibernate descarregar antes o que a requisição gravou na transação. */
    private String papel(String conta, String estudo) {
        return vinculos.papelDe(UUID.fromString(conta), UUID.fromString(estudo)).map(Enum::name).orElse(null);
    }
}
