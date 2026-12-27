package UEPB.ESWII.ClinicalStudyPB;

import static UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.ESTUDO_A;
import static UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.ESTUDO_B;
import static UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.PARTICIPACAO_P;
import static UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.PARTICIPACAO_Q;
import static UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento.enviar;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.security.Operacao;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.Caso;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.Cenario;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo.Recursos;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;
import jakarta.persistence.EntityManager;

/**
 * T176 (Sprint 5, PBI-33, RF31): isolamento entre estudos, endpoint por endpoint da lista da T173, no cenário do
 * {@link CenarioPapeisPorEstudo} (P pesquisadora no A e participante no B; Q participante do B; R pesquisador só do
 * B). No CI o job "Backend (testes no PostgreSQL)" roda esta classe no PostgreSQL 16; localmente, no H2.
 *
 * <p>Nas escritas recusadas, o teste compara uma fotografia de todas as tabelas antes e depois da requisição
 * (RQ-T176-02, "não grava"), depois de descarregar o contexto do Hibernate. Cada teste roda na sua transação, desfeita
 * no fim, então os dados do cenário não vazam para outros testes.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IsolamentoEntreEstudosTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManager em;

    private Cenario cenario;
    private String p;
    private String q;
    private String r;
    private String coordenador;
    private String admin;

    @BeforeEach
    void montar() throws Exception {
        cenario = CenarioPapeisPorEstudo.montar(jdbc, dataSource);
        p = TokenDeTeste.doisPapeis(mvc);
        q = TokenDeTeste.bearer(mvc, TokenDeTeste.PARTICIPANTE);
        r = TokenDeTeste.bearer(mvc, CenarioPapeisPorEstudo.EMAIL_R, CenarioPapeisPorEstudo.SENHA);
        coordenador = TokenDeTeste.bearer(mvc, TokenDeTeste.COORDENADOR);
        admin = TokenDeTeste.bearer(mvc, TokenDeTeste.ADMIN);
    }

    static Stream<Caso> casos() {
        return CenarioPapeisPorEstudo.catalogo().stream();
    }

    @Test
    @DisplayName("O catálogo é a lista de endpoints da T173 (mesmos métodos, caminhos e operações)")
    void catalogoIgualAoDaT173() {
        List<String> daT173 = AutorizacaoNosEndpointsTest.casos().map(c -> normalizar(c.metodo(), c.url(), c.operacao()))
                .sorted().toList();
        List<String> daT176 = casos().map(c -> normalizar(c.metodo(), c.url(), c.operacao())).sorted().toList();
        assertThat(daT176).hasSize(50).containsExactlyElementsOf(daT173);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casos")
    @DisplayName("RQ-T176-02: o papel em um estudo não vale no outro (P no B, R no A); escrita recusada não grava")
    void papelNaoValeNoOutroEstudo(Caso caso) throws Exception {
        // controle: no próprio estudo, a leitura passa pelas duas camadas
        if (caso.operacao() == Operacao.LER) {
            assertPassa(caso, p, cenario.a());
            assertPassa(caso, r, cenario.b());
        }
        assertRecusado(caso, p, cenario.b());
        assertRecusado(caso, r, cenario.a());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casos")
    @DisplayName("RQ-T176-04: o papel de participante não lê nem escreve nada pela API de estudos (403) e não grava")
    void participanteNaoUsaAApiDeEstudos(Caso caso) throws Exception {
        String antes = fotografia();
        MvcResult resposta = enviar(mvc, caso.metodo(), cenario.b().resolver(caso.url()), q,
                corpo(caso, cenario.b())).andReturn();
        assertThat(resposta.getResponse().getStatus()).as("Q (participante) em %s", caso).isEqualTo(403);
        assertThat(fotografia()).as("Q gravou em %s", caso).isEqualTo(antes);
    }

    @Test
    @DisplayName("RQ-T176-03: P como participante só lê as próprias participações em /api/me e nada do B pela API de estudos")
    void participanteSoLeOsProprios() throws Exception {
        List<String> estudos = JsonPath.read(corpoDe("GET", "/api/me/estudos", p), "$[*].estudoId");
        assertThat(estudos).containsExactly(ESTUDO_B);
        assertThat(status("GET", "/api/me/estudos/" + ESTUDO_B, p)).isEqualTo(200);
        assertThat(status("GET", "/api/me/estudos/" + ESTUDO_A, p)).isEqualTo(404);

        List<String> historico = JsonPath.read(corpoDe("GET", "/api/me/visitas/historico?tamanho=100", p),
                "$..participacaoId");
        List<String> proximas = JsonPath.read(corpoDe("GET", "/api/me/visitas/proximas", p), "$..participacaoId");
        assertThat(historico).isNotEmpty();
        assertThat(Stream.concat(historico.stream(), proximas.stream()).distinct()).containsOnly(PARTICIPACAO_P);
        assertThat(status("GET", "/api/me/visitas/proximas?estudoId=" + ESTUDO_A, p)).isEqualTo(200);
        assertThat(corpoDe("GET", "/api/me/visitas/proximas?estudoId=" + ESTUDO_A, p)).isEqualTo("[]");

        // a visita de Q não é de P: 404 nas duas ações do participante, sem gravar nada
        String visitaDeQ = jdbc.queryForObject("SELECT CAST(id AS VARCHAR) FROM visitas_agendadas WHERE "
                + "participacao_id = CAST(? AS UUID) ORDER BY id LIMIT 1", String.class, PARTICIPACAO_Q);
        String antes = fotografia();
        assertThat(status("POST", "/api/me/visitas/" + visitaDeQ + "/confirmacao", p)).isEqualTo(404);
        assertThat(enviar(mvc, "POST", "/api/me/visitas/" + visitaDeQ + "/pedidos-reagendamento", p,
                "{\"motivo\":\"Pedido de outra pessoa\"}").andReturn().getResponse().getStatus()).isEqualTo(404);
        assertThat(fotografia()).isEqualTo(antes);

        // e Q não vê a participação de P
        List<String> deQ = JsonPath.read(corpoDe("GET", "/api/me/visitas/historico?tamanho=100", q), "$..participacaoId");
        assertThat(deQ).doesNotContain(PARTICIPACAO_P);
        assertThat(status("GET", "/api/estudos/" + ESTUDO_B, p)).isEqualTo(404);
    }

    @Test
    @DisplayName("RQ-T176-05: vínculo removido perde o acesso na requisição seguinte, com o mesmo token")
    void vinculoRemovido() throws Exception {
        assertThat(status("GET", "/api/estudos/" + ESTUDO_A, p)).isEqualTo(200);
        assertThat(status("GET", "/api/estudos/" + ESTUDO_B, r)).isEqualTo(200);

        jdbc.update("DELETE FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID) AND estudo_id = CAST(? AS UUID)",
                cenario.p().toString(), ESTUDO_A);
        jdbc.update("DELETE FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID)", cenario.r().toString());

        assertThat(status("GET", "/api/estudos/" + ESTUDO_A, p)).isEqualTo(404);
        assertThat(status("GET", "/api/estudos/" + ESTUDO_B, r)).isEqualTo(404);
        List<String> lista = JsonPath.read(corpoDe("GET", "/api/estudos", r), "$[*].id");
        assertThat(lista).isEmpty();
    }

    @Test
    @DisplayName("RQ-T176-05: conta desativada perde o acesso na requisição seguinte, com o mesmo token (401)")
    void contaDesativada() throws Exception {
        assertThat(status("GET", "/api/estudos/" + ESTUDO_A, p)).isEqualTo(200);
        assertThat(status("GET", "/api/me/estudos", p)).isEqualTo(200);

        jdbc.update("UPDATE usuarios SET ativo = FALSE WHERE id = CAST(? AS UUID)", cenario.p().toString());

        assertThat(status("GET", "/api/estudos/" + ESTUDO_A, p)).isEqualTo(401);
        assertThat(status("GET", "/api/me/estudos", p)).isEqualTo(401);
        assertThat(status("GET", "/api/auth/me", p)).isEqualTo(401);
        // as outras contas seguem normais
        assertThat(status("GET", "/api/estudos/" + ESTUDO_B, r)).isEqualTo(200);
    }

    @Test
    @DisplayName("RQ-T176-06: o coordenador lê e escreve recrutamento nos dois estudos; o administrador não acessa estudos")
    void perfisGlobais() throws Exception {
        // os dois estudos do seed estão em execução; a inclusão de candidato exige recrutamento (regra da Sprint 2)
        jdbc.update("UPDATE estudos SET status = 'RECRUTAMENTO' WHERE id IN (CAST(? AS UUID), CAST(? AS UUID))",
                ESTUDO_A, ESTUDO_B);
        String candidato = "{\"nomeFicticio\":\"Pessoa coordenador T176 (Ficticia)\",\"dataNascimento\":\"1990-01-01\"}";
        for (Recursos estudo : List.of(cenario.a(), cenario.b())) {
            assertThat(status("GET", "/api/estudos/" + estudo.estudo() + "/candidatos", coordenador)).isEqualTo(200);
            assertThat(status("GET", "/api/candidatos/" + estudo.candidato(), coordenador)).isEqualTo(200);
            MvcResult criado = enviar(mvc, "POST", "/api/estudos/" + estudo.estudo() + "/candidatos", coordenador,
                    candidato).andReturn();
            assertThat(criado.getResponse().getStatus()).as(criado.getResponse().getContentAsString()).isEqualTo(201);

            assertThat(status("GET", "/api/estudos/" + estudo.estudo(), admin)).isEqualTo(403);
            assertThat(status("GET", "/api/estudos/" + estudo.estudo() + "/candidatos", admin)).isEqualTo(403);
        }
        assertThat(status("GET", "/api/estudos", admin)).isEqualTo(403);
    }

    private void assertPassa(Caso caso, String token, Recursos estudo) throws Exception {
        MvcResult resposta = enviar(mvc, caso.metodo(), estudo.resolver(caso.url()), token, corpo(caso, estudo))
                .andReturn();
        int codigo = resposta.getResponse().getStatus();
        String corpo = resposta.getResponse().getContentAsString();
        assertThat(codigo).as("controle em %s: %s", caso, corpo).isNotEqualTo(403);
        if (codigo == 404) {
            // 404 de regra (ex.: participação sem retirada), nunca o do estudo
            assertThat(corpo).as("controle em %s", caso).doesNotContain("Estudo não encontrado");
        }
    }

    /** Pesquisador no estudo errado: 404 do estudo (403 da camada 1 na escrita de recrutamento), sem gravar. */
    private void assertRecusado(Caso caso, String token, Recursos estudo) throws Exception {
        String antes = caso.escrita() ? fotografia() : null;
        MvcResult resposta = enviar(mvc, caso.metodo(), estudo.resolver(caso.url()), token, corpo(caso, estudo))
                .andReturn();
        String corpo = resposta.getResponse().getContentAsString();
        if (caso.operacao() == Operacao.ESCREVER_RECRUTAMENTO) {
            assertThat(resposta.getResponse().getStatus()).as("%s no estudo %s: %s", caso, estudo.estudo(), corpo)
                    .isEqualTo(403);
        } else {
            assertThat(resposta.getResponse().getStatus()).as("%s no estudo %s: %s", caso, estudo.estudo(), corpo)
                    .isEqualTo(404);
            assertThat((String) JsonPath.read(corpo, "$.mensagem")).isEqualTo("Estudo não encontrado: " + estudo.estudo());
        }
        if (antes != null) {
            assertThat(fotografia()).as("%s no estudo %s gravou", caso, estudo.estudo()).isEqualTo(antes);
        }
    }

    /**
     * Conteúdo de todas as tabelas da aplicação (menos o histórico do Flyway), linha por linha e em ordem, para
     * comparar antes e depois de uma escrita recusada.
     */
    private String fotografia() {
        em.flush();
        List<String> tabelas = jdbc.queryForList("SELECT table_name FROM information_schema.tables WHERE "
                + "LOWER(table_schema) = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name", String.class);
        Map<String, List<String>> fotografia = new TreeMap<>();
        for (String tabela : tabelas) {
            if (tabela.equalsIgnoreCase("flyway_schema_history")) {
                continue;
            }
            fotografia.put(tabela.toLowerCase(), jdbc.queryForList("SELECT * FROM " + tabela).stream()
                    .map(linha -> new TreeMap<>(linha).entrySet().stream()
                            .map(e -> e.getKey().toLowerCase() + "=" + texto(e.getValue()))
                            .collect(Collectors.joining(",")))
                    .sorted().toList());
        }
        assertThat(fotografia).containsKeys("estudos", "candidatos", "participacoes", "visitas_agendadas");
        return fotografia.toString();
    }

    private static String texto(Object valor) {
        return valor instanceof byte[] bytes ? Arrays.toString(bytes) : String.valueOf(valor);
    }

    private static String corpo(Caso caso, Recursos estudo) {
        return caso.corpo() == null ? null : estudo.resolver(caso.corpo());
    }

    private int status(String metodo, String url, String token) throws Exception {
        return enviar(mvc, metodo, url, token, null).andReturn().getResponse().getStatus();
    }

    private String corpoDe(String metodo, String url, String token) throws Exception {
        MvcResult resposta = enviar(mvc, metodo, url, token, null).andReturn();
        assertThat(resposta.getResponse().getStatus()).as("%s %s: %s", metodo, url,
                resposta.getResponse().getContentAsString()).isEqualTo(200);
        return resposta.getResponse().getContentAsString();
    }

    private static String normalizar(String metodo, String url, Operacao operacao) {
        return metodo + " " + url.replaceAll("[0-9a-f]{8}-[0-9a-f-]{27}", "{id}").replaceAll("\\{[a-z]+\\}", "{id}")
                + " -> " + operacao;
    }
}
