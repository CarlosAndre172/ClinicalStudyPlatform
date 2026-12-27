package UEPB.ESWII.ClinicalStudyPB;

import static UEPB.ESWII.ClinicalStudyPB.support.BancoDemo.CONTA_DOIS_PAPEIS;
import static UEPB.ESWII.ClinicalStudyPB.support.BancoDemo.ESTUDO_PAPEIS_A;
import static UEPB.ESWII.ClinicalStudyPB.support.BancoDemo.ESTUDO_PAPEIS_B;
import static UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento.enviar;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.support.BancoDemo;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioPapeisPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

/**
 * T177 (Sprint 5, PBI-33, RF31, RQ-T177-01 e 02): os dados de demonstração da conta de dois papéis no
 * {@code R__demo_33_papeis_por_estudo.sql} e o isolamento deles pela API, com a carga demo inteira na transação do
 * teste (desfeita no fim).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DemoPapeisPorEstudoTest {

    private static final String SCRIPT = "db/demo/R__demo_33_papeis_por_estudo.sql";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void carregar() {
        CenarioPapeisPorEstudo.carregarDemo(dataSource);
    }

    @Test
    @DisplayName("Conta de dois papéis, estudos A e B e vínculos como na seção 8 das convenções")
    void dados() {
        Map<String, Object> conta = jdbc.queryForMap("SELECT perfil, ativo FROM usuarios WHERE email = ?",
                CONTA_DOIS_PAPEIS);
        assertThat(conta.get("perfil")).isEqualTo("PESQUISADOR");
        assertThat(conta.get("ativo")).isEqualTo(true);

        assertThat(jdbc.queryForList("SELECT e.titulo || '|' || e.status || '|' || u.email FROM estudos e "
                + "JOIN usuarios u ON u.id = e.responsavel_id WHERE e.id IN (CAST(? AS UUID), CAST(? AS UUID)) "
                + "ORDER BY e.titulo", String.class, ESTUDO_PAPEIS_A, ESTUDO_PAPEIS_B))
                .containsExactly("Demo - Papéis por estudo A|EXECUCAO|" + CONTA_DOIS_PAPEIS,
                        "Demo - Papéis por estudo B|EXECUCAO|demo.pesquisador@clinicalstudy.test");

        assertThat(vinculosDe(ESTUDO_PAPEIS_A)).containsExactly(CONTA_DOIS_PAPEIS + ":PESQUISADOR");
        assertThat(vinculosDe(ESTUDO_PAPEIS_B)).containsExactlyInAnyOrder(CONTA_DOIS_PAPEIS + ":PARTICIPANTE",
                "demo.pesquisador@clinicalstudy.test:PESQUISADOR");

        // no B, a conta é o CAND-001 incluído, com duas visitas AGENDADA no futuro
        assertThat(jdbc.queryForObject("SELECT c.codigo || '|' || c.nome_ficticio || '|' || c.situacao FROM candidatos c "
                + "JOIN usuarios u ON u.id = c.usuario_id WHERE u.email = ?", String.class, CONTA_DOIS_PAPEIS))
                .isEqualTo("CAND-001|Pessoa Ípsilon (Ficticia)|INCLUIDO");
        List<Map<String, Object>> visitas = jdbc.queryForList("SELECT va.situacao, va.data_hora_agendada FROM "
                + "visitas_agendadas va JOIN participacoes p ON p.id = va.participacao_id WHERE p.estudo_id = "
                + "CAST(? AS UUID) ORDER BY va.data_hora_agendada", ESTUDO_PAPEIS_B);
        assertThat(visitas).hasSize(2).allSatisfy(v -> {
            assertThat(v.get("situacao")).isEqualTo("AGENDADA");
            assertThat(((java.sql.Timestamp) v.get("data_hora_agendada")).toLocalDateTime())
                    .isAfter(LocalDateTime.now());
        });
        // o A não tem participante
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM participacoes WHERE estudo_id = CAST(? AS UUID)",
                Integer.class, ESTUDO_PAPEIS_A)).isZero();
    }

    @Test
    @DisplayName("RQ-T177-02: rodar o script de novo não duplica nada")
    void repetivel() {
        Map<String, Integer> antes = contagens();
        var conexao = DataSourceUtils.getConnection(dataSource);
        ScriptUtils.executeSqlScript(conexao, new ClassPathResource(SCRIPT));
        ScriptUtils.executeSqlScript(conexao, new ClassPathResource(SCRIPT));
        assertThat(contagens()).isEqualTo(antes);
    }

    @Test
    @DisplayName("Pela API: a conta abre o A e recebe 404 no B; no app vê só o B; o responsável do B não vê o A")
    void isolamentoDaDemonstracao() throws Exception {
        String conta = TokenDeTeste.bearer(mvc, CONTA_DOIS_PAPEIS);
        String responsavelB = TokenDeTeste.bearer(mvc, "demo.pesquisador@clinicalstudy.test");

        assertThat(status("/api/estudos/" + ESTUDO_PAPEIS_A, conta)).isEqualTo(200);
        assertThat(status("/api/estudos/" + ESTUDO_PAPEIS_B, conta)).isEqualTo(404);
        List<String> meus = JsonPath.read(enviar(mvc, "GET", "/api/me/estudos", conta, null).andReturn()
                .getResponse().getContentAsString(), "$[*].estudoId");
        assertThat(meus).containsExactly(ESTUDO_PAPEIS_B);
        List<String> proximas = JsonPath.read(enviar(mvc, "GET", "/api/me/visitas/proximas", conta, null).andReturn()
                .getResponse().getContentAsString(), "$[*].estudoId");
        assertThat(proximas).hasSize(2).containsOnly(ESTUDO_PAPEIS_B);

        assertThat(status("/api/estudos/" + ESTUDO_PAPEIS_B, responsavelB)).isEqualTo(200);
        assertThat(status("/api/estudos/" + ESTUDO_PAPEIS_A, responsavelB)).isEqualTo(404);

        // login devolve os dois vínculos (T175)
        String login = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/auth/login").contentType("application/json")
                        .content("{\"email\":\"" + CONTA_DOIS_PAPEIS + "\",\"senha\":\"" + TokenDeTeste.SENHA_SEED + "\"}"))
                .andReturn().getResponse().getContentAsString();
        List<String> papeis = JsonPath.read(login, "$.vinculos[*].papel");
        assertThat(papeis).containsExactly("PESQUISADOR", "PARTICIPANTE");
    }

    private List<String> vinculosDe(String estudo) {
        return jdbc.queryForList("SELECT u.email || ':' || v.papel FROM vinculos_estudo v JOIN usuarios u "
                + "ON u.id = v.usuario_id WHERE v.estudo_id = CAST(? AS UUID) ORDER BY v.papel DESC, u.email",
                String.class, estudo);
    }

    private Map<String, Integer> contagens() {
        Map<String, Integer> contagens = new java.util.TreeMap<>();
        for (String tabela : BancoDemo.TABELAS) {
            contagens.put(tabela, jdbc.queryForObject("SELECT COUNT(*) FROM " + tabela, Integer.class));
        }
        contagens.put("vinculos_estudo", jdbc.queryForObject("SELECT COUNT(*) FROM vinculos_estudo", Integer.class));
        return contagens;
    }

    private int status(String url, String token) throws Exception {
        return enviar(mvc, "GET", url, token, null).andReturn().getResponse().getStatus();
    }
}
