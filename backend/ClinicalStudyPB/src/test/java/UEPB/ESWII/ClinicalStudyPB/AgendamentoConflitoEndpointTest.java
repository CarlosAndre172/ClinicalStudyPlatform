package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.support.CenarioSolicitacao;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioSolicitacao.Participacao;
import UEPB.ESWII.ClinicalStudyPB.support.FormatoDeErro;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

/** T181: as três operações devolvem o mesmo contrato de erro quando há sobreposição de horário. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AgendamentoConflitoEndpointTest {

    private static final String TITULO = "Estudo fictício RF23";
    private static final String VISITA = "Triagem";
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private Clock clock;

    private CenarioSolicitacao cenario;
    private Participacao participacao;
    private UUID primeiraId;
    private UUID retornoPrevisto;
    private LocalDateTime inicio;
    private LocalDateTime termino;
    private String coordenador;

    @BeforeEach
    void preparar() throws Exception {
        cenario = new CenarioSolicitacao(jdbc, clock);
        UUID estudo = cenario.novoEstudo("EXECUCAO");
        jdbc.update("UPDATE estudos SET titulo = ? WHERE id = CAST(? AS UUID)", TITULO, estudo.toString());
        participacao = cenario.novaParticipacao(estudo);
        // A participação começa em hoje - 10; ambas as janelas incluem hoje + 4.
        UUID triagem = visitaPrevista(estudo, VISITA, 14, 1, 90);
        retornoPrevisto = visitaPrevista(estudo, "Retorno", 15, 2, 60);
        coordenador = TokenDeTeste.bearer(mvc, TokenDeTeste.COORDENADOR);
        inicio = LocalDate.now(clock).plusDays(4).atTime(9, 0);
        termino = inicio.plusMinutes(90);
        primeiraId = criarAgendamento(triagem, inicio);
    }

    @Test
    @DisplayName("T181: POST de agendamento recusa sobreposição com mensagem e detalhes completos")
    void agendarComConflito() throws Exception {
        conferirConflito(agendar(retornoPrevisto, termino.minusMinutes(1)));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM visitas_agendadas WHERE participacao_id = CAST(? AS UUID)",
                Integer.class, participacao.id().toString())).isEqualTo(1);
    }

    @Test
    @DisplayName("T181: PUT de reagendamento usa o mesmo formato de erro e preserva o horário anterior")
    void reagendarComConflito() throws Exception {
        UUID retorno = criarAgendamento(retornoPrevisto, termino);
        conferirConflito(mvc.perform(put("/api/visitas-agendadas/{id}", retorno)
                .header("Authorization", coordenador)
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpoHorario(termino.minusMinutes(1)))));
        conferirHorarioOriginal(retorno);
    }

    @Test
    @DisplayName("T181: atendimento de solicitação usa o mesmo formato e mantém o pedido pendente")
    void atenderComConflito() throws Exception {
        UUID retorno = criarAgendamento(retornoPrevisto, termino);
        UUID pedido = cenario.novaSolicitacao(participacao, "REAGENDAMENTO", retorno, "PENDENTE");
        conferirConflito(mvc.perform(post("/api/solicitacoes/{id}/atendimento", pedido)
                .header("Authorization", coordenador)
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpoHorario(termino.minusMinutes(1)))));
        conferirHorarioOriginal(retorno);
        assertThat(jdbc.queryForObject("SELECT situacao FROM solicitacoes_participante WHERE id = CAST(? AS UUID)",
                String.class, pedido.toString())).isEqualTo("PENDENTE");
    }

    private UUID visitaPrevista(UUID estudo, String nome, int dia, int ordem, int duracao) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem, duracao_minutos) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, 3, ?, ?)",
                id.toString(), estudo.toString(), nome, dia, ordem, duracao);
        return id;
    }

    private ResultActions agendar(UUID prevista, LocalDateTime horario) throws Exception {
        return mvc.perform(post("/api/participacoes/{id}/visitas-agendadas", participacao.id())
                .header("Authorization", coordenador)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"visitaPlanejadaId\":\"" + prevista + "\",\"dataHora\":\"" + horario + "\"}"));
    }

    private UUID criarAgendamento(UUID prevista, LocalDateTime horario) throws Exception {
        String corpo = agendar(prevista, horario).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return UUID.fromString(JsonPath.<String>read(corpo, "$.id"));
    }

    private static String corpoHorario(LocalDateTime horario) {
        return "{\"dataHora\":\"" + horario + "\"}";
    }

    private void conferirConflito(ResultActions resposta) throws Exception {
        FormatoDeErro.conferir(resposta, 409, "CONFLITO_DE_HORARIO");
        String mensagem = "Conflito de horário com «" + VISITA + "» (" + TITULO + "), de "
                + inicio.format(FORMATO) + " a " + termino.format(FORMATO) + ".";
        String corpo = resposta.andExpect(jsonPath("$.mensagem").value(mensagem))
                .andExpect(jsonPath("$.erro").value(mensagem))
                .andExpect(jsonPath("$.detalhes.visitaAgendadaId").value(primeiraId.toString()))
                .andExpect(jsonPath("$.detalhes.visitaNome").value(VISITA))
                .andExpect(jsonPath("$.detalhes.estudoTitulo").value(TITULO))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Map<String, Object> detalhes = JsonPath.read(corpo, "$.detalhes");
        assertThat(detalhes).containsOnlyKeys("visitaAgendadaId", "visitaNome", "estudoTitulo",
                "dataHora", "dataHoraTermino");
        assertThat(OffsetDateTime.parse((String) detalhes.get("dataHora")))
                .isEqualTo(inicio.atZone(clock.getZone()).toOffsetDateTime());
        assertThat(OffsetDateTime.parse((String) detalhes.get("dataHoraTermino")))
                .isEqualTo(termino.atZone(clock.getZone()).toOffsetDateTime());
    }

    private void conferirHorarioOriginal(UUID retorno) {
        Timestamp horario = jdbc.queryForObject("SELECT data_hora_agendada FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                Timestamp.class, retorno.toString());
        assertThat(horario.toLocalDateTime()).isEqualTo(termino);
    }
}
