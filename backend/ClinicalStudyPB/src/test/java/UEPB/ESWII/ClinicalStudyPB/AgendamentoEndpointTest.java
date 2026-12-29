package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AgendamentoEndpointTest {

    private static final String ESTUDO = "d6300000-0000-4000-8000-000000001901";
    private static final String PARTICIPACAO_P1 = "d6300000-0000-4000-8000-000000001921";
    private static final String PARTICIPACAO_P3 = "d6300000-0000-4000-8000-000000001923";
    private static final String TRIAGEM = "d6300000-0000-4000-8000-000000001931";
    private static final String RETORNO_PREVISTO = "d6300000-0000-4000-8000-000000001932";
    private static final String RETORNO_30_P1 = "d6300000-0000-4000-8000-000000001982";
    private static final String INEXISTENTE = "d6300000-0000-4000-8000-000000009999";
    private static final String ISO_COM_FUSO =
            "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}(:\\d{2}(\\.\\d+)?)?[+-]\\d{2}:\\d{2}";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DataSource dataSource;
    @Autowired
    private Clock clock;

    private String coordenador;
    private String pesquisador;
    private String administrador;

    @BeforeEach
    void carregarDadosDeDemonstracao() throws Exception {
        Connection conexao = DataSourceUtils.getConnection(dataSource);
        ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/R__dados_demonstracao.sql"));
        ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/R__demo_19_visitas_agendadas.sql"));
        // RF31 (T173): vínculos por estudo dos dados de demonstração (o pesquisador do seed lê o estudo demo)
        ScriptUtils.executeSqlScript(conexao, new ClassPathResource("db/demo/R__demo_33_papeis_por_estudo.sql"));
        coordenador = TokenDeTeste.bearer(mvc, TokenDeTeste.COORDENADOR);
        pesquisador = TokenDeTeste.bearer(mvc, TokenDeTeste.PESQUISADOR);
        administrador = TokenDeTeste.bearer(mvc, TokenDeTeste.ADMIN);
    }

    @Test
    @DisplayName("Coordenador e pesquisador consultam visitas do participante e progresso da agenda")
    void consultasDeVisitasEProgresso() throws Exception {
        for (String token : new String[] {coordenador, pesquisador}) {
            mvc.perform(get("/api/participacoes/{id}/visitas", PARTICIPACAO_P1).header("Authorization", token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].nome").value("Triagem"))
                    .andExpect(jsonPath("$[0].agendamento.situacao").value("REALIZADA"))
                    .andExpect(jsonPath("$[0].duracaoMinutos").value(60))
                    .andExpect(jsonPath("$[0].dataHoraTermino").isNotEmpty())
                    .andExpect(jsonPath("$[0].agendamento.duracaoMinutos").value(60))
                    .andExpect(jsonPath("$[2].duracaoMinutos").value(60))
                    .andExpect(jsonPath("$[2].dataHoraTermino").value(nullValue()))
                    .andExpect(jsonPath("$[2].agendamento").value(nullValue()));
        }

        mvc.perform(get("/api/estudos/{id}/agenda/participantes", ESTUDO)
                        .header("Authorization", coordenador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].codigo").value("CAND-001"))
                .andExpect(jsonPath("$[0].visitasPrevistas").value(3))
                .andExpect(jsonPath("$[0].visitasAgendadas").value(2))
                .andExpect(jsonPath("$[2].visitasAgendadas").value(0));
    }

    @Test
    @DisplayName("Coordenador agenda (201 com Location) e reagenda (200) uma visita")
    void criaEAtualizaAgendamento() throws Exception {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("UPDATE visitas_planejadas SET duracao_minutos = ? WHERE id = CAST(? AS UUID)", 90, TRIAGEM);
        String hoje = LocalDate.now(clock).toString();
        String resposta = mvc.perform(post("/api/participacoes/{id}/visitas-agendadas", PARTICIPACAO_P3)
                        .header("Authorization", coordenador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"visitaPlanejadaId\":\"" + TRIAGEM + "\",\"dataHora\":\"" + hoje + "T10:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/visitas-agendadas/")))
                .andExpect(jsonPath("$.situacao").value("AGENDADA"))
                .andExpect(jsonPath("$.participacaoId").value(PARTICIPACAO_P3))
                .andExpect(jsonPath("$.dataHora").value(matchesPattern(ISO_COM_FUSO)))
                .andExpect(jsonPath("$.duracaoMinutos").value(90))
                .andExpect(jsonPath("$.dataHoraTermino").value(hoje + "T11:30:00-03:00"))
                .andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(resposta, "$.id");
        // RF23: verifica que a duração retornada também foi persistida.
        assertThat(jdbc.queryForObject("SELECT duracao_minutos FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                Integer.class, id)).isEqualTo(90);

        mvc.perform(put("/api/visitas-agendadas/{id}", id)
                        .header("Authorization", coordenador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataHora\":\"" + hoje + "T11:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.dataHora").value(matchesPattern(ISO_COM_FUSO)))
                .andExpect(jsonPath("$.duracaoMinutos").value(90))
                .andExpect(jsonPath("$.dataHoraTermino").value(hoje + "T12:30:00-03:00"));

        mvc.perform(put("/api/visitas-agendadas/{id}", RETORNO_30_P1)
                        .header("Authorization", coordenador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataHora\":\"" + LocalDate.now(clock).plusDays(11) + "T10:00\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("RF23: aceita visitas adjacentes e devolve 409 com detalhes no reagendamento sobreposto")
    void reagendamentoComConflitoDeHorario() throws Exception {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        LocalDate hoje = LocalDate.now(clock);
        jdbc.update("UPDATE participacoes SET data_inclusao = ? WHERE id = CAST(? AS UUID)",
                java.sql.Date.valueOf(hoje), PARTICIPACAO_P3);
        jdbc.update("UPDATE visitas_planejadas SET duracao_minutos = 90 WHERE id = CAST(? AS UUID)", TRIAGEM);
        jdbc.update("UPDATE visitas_planejadas SET dia_previsto = 1, tolerancia = 1, duracao_minutos = 60 "
                + "WHERE id = CAST(? AS UUID)", RETORNO_PREVISTO);

        String primeira = agendarP3(TRIAGEM, hoje.atTime(9, 0));
        String segunda = agendarP3(RETORNO_PREVISTO, hoje.atTime(10, 30));
        String primeiraId = com.jayway.jsonpath.JsonPath.read(primeira, "$.id");
        String segundaId = com.jayway.jsonpath.JsonPath.read(segunda, "$.id");

        String resposta = mvc.perform(put("/api/visitas-agendadas/{id}", segundaId)
                        .header("Authorization", coordenador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataHora\":\"" + hoje.atTime(10, 29) + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigoRegra").value("CONFLITO_DE_HORARIO"))
                .andExpect(jsonPath("$.codigo").value("CONFLITO_DE_HORARIO"))
                .andExpect(jsonPath("$.detalhes.visitaAgendadaId").value(primeiraId))
                .andExpect(jsonPath("$.detalhes.visitaNome").value("Triagem"))
                .andExpect(jsonPath("$.detalhes.estudoTitulo").value("Demo - Acompanhamento de participantes"))
                .andReturn().getResponse().getContentAsString();
        String inicio = com.jayway.jsonpath.JsonPath.read(resposta, "$.detalhes.dataHora");
        String termino = com.jayway.jsonpath.JsonPath.read(resposta, "$.detalhes.dataHoraTermino");
        assertThat(OffsetDateTime.parse(inicio)).isEqualTo(hoje.atTime(9, 0).atZone(clock.getZone()).toOffsetDateTime());
        assertThat(OffsetDateTime.parse(termino)).isEqualTo(hoje.atTime(10, 30).atZone(clock.getZone()).toOffsetDateTime());
        assertThat(jdbc.queryForObject("SELECT data_hora_agendada FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                java.sql.Timestamp.class, segundaId).toLocalDateTime()).isEqualTo(hoje.atTime(10, 30));
    }

    private String agendarP3(String prevista, LocalDateTime horario) throws Exception {
        return mvc.perform(post("/api/participacoes/{id}/visitas-agendadas", PARTICIPACAO_P3)
                        .header("Authorization", coordenador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"visitaPlanejadaId\":\"" + prevista + "\",\"dataHora\":\"" + horario + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    @Test
    @DisplayName("Agenda filtra datas e situação e respeita página e tamanho")
    void filtraEPaginaAgenda() throws Exception {
        // A visita de demonstração é criada com current_date do banco, que pode estar em outro fuso
        // (ex.: CI em UTC) e cair num dia diferente do relógio da aplicação; por isso lê a data do próprio dado.
        String hoje = new JdbcTemplate(dataSource).queryForObject(
                "select cast(cast(data_hora_agendada as date) as varchar) from visitas_agendadas "
                        + "where id = cast('d6300000-0000-4000-8000-000000001983' as uuid)", String.class);
        mvc.perform(get("/api/estudos/{id}/agenda", ESTUDO)
                        .header("Authorization", pesquisador)
                        .param("de", hoje)
                        .param("ate", hoje)
                        .param("situacao", "AGENDADA")
                        .param("pagina", "0")
                        .param("tamanho", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(1))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.totalPaginas").value(1))
                .andExpect(jsonPath("$.conteudo[0].situacao").value("AGENDADA"));

        // Sem nenhum filtro (de, ate e situacao ausentes): todas as visitas do estudo, sem parâmetro nulo no SQL
        mvc.perform(get("/api/estudos/{id}/agenda", ESTUDO).header("Authorization", pesquisador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(3));
    }

    @Test
    @DisplayName("Permissões e recursos inexistentes retornam 401, 403 e 404")
    void autorizacaoERecursosAusentes() throws Exception {
        mvc.perform(get("/api/estudos/{id}/agenda", ESTUDO))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/estudos/{id}/agenda", ESTUDO).header("Authorization", administrador))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
        mvc.perform(post("/api/participacoes/{id}/visitas-agendadas", PARTICIPACAO_P3)
                        .header("Authorization", pesquisador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"visitaPlanejadaId\":\"" + TRIAGEM + "\",\"dataHora\":\""
                                + LocalDate.now(clock) + "T10:00\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/estudos/{id}/agenda", INEXISTENTE).header("Authorization", coordenador))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RECURSO_NAO_ENCONTRADO"));
        mvc.perform(get("/api/participacoes/{id}/visitas", INEXISTENTE).header("Authorization", coordenador))
                .andExpect(status().isNotFound());
    }
}
