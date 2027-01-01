package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.sql.Date;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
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
import jakarta.persistence.EntityManager;

/** RF23 (T181 e T183): contrato de erro, fronteiras e persistência do conflito de horário. */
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
    private EntityManager entityManager;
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
    @DisplayName("RQ-T183-01: um minuto antes do término dá 409 com detalhes completos (T181)")
    void agendarComConflito() throws Exception {
        conferirConflito(agendar(retornoPrevisto, termino.minusMinutes(1)));
        conferirSemNovoAgendamento();
    }

    @ParameterizedTest(name = "Início a {0} minutos do início da primeira visita")
    @ValueSource(ints = {-60, 90})
    @DisplayName("RQ-T183-01: permite intervalos que apenas se tocam, nos dois sentidos")
    void aceitaIntervalosAdjacentes(int deslocamento) throws Exception {
        LocalDateTime novoInicio = inicio.plusMinutes(deslocamento);
        conferirNovoAgendamento(agendar(retornoPrevisto, novoInicio), novoInicio);
    }

    @ParameterizedTest(name = "Deslocamento {0} min e duração {1} min")
    @CsvSource({"15, 30", "-15, 120", "0, 90"})
    @DisplayName("RQ-T183-03: rejeita intervalo contido, que contém e idêntico")
    void rejeitaTiposDeSobreposicao(int deslocamento, int duracao) throws Exception {
        entityManager.flush();
        jdbc.update("UPDATE visitas_planejadas SET duracao_minutos = ? WHERE id = CAST(? AS UUID)",
                duracao, retornoPrevisto.toString());
        entityManager.clear();

        conferirConflito(agendar(retornoPrevisto, inicio.plusMinutes(deslocamento)));
        conferirSemNovoAgendamento();
    }

    @Test
    @DisplayName("RQ-T183-02: visita cancelada não impede outro agendamento no mesmo horário")
    void canceladaNaoBloqueia() throws Exception {
        prepararSituacao("CANCELADA");
        conferirNovoAgendamento(agendar(retornoPrevisto, inicio), inicio);
        assertThat(jdbc.queryForObject("SELECT situacao FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                String.class, primeiraId.toString())).isEqualTo("CANCELADA");
    }

    @ParameterizedTest
    @ValueSource(strings = {"REALIZADA", "AUSENTE"})
    @DisplayName("RQ-T183-02: realizada e ausente continuam ocupando o intervalo")
    void desfechosContinuamBloqueando(String situacao) throws Exception {
        prepararSituacao(situacao);
        conferirConflito(agendar(retornoPrevisto, inicio.plusMinutes(30)));
        conferirSemNovoAgendamento();
        assertThat(jdbc.queryForObject("SELECT situacao FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                String.class, primeiraId.toString())).isEqualTo(situacao);
    }

    @Test
    @DisplayName("RQ-T183-04: a mesma conta conflita em estudos diferentes, com identificação do estudo")
    void mesmaContaEmEstudosDiferentes() throws Exception {
        UUID outroEstudo = cenario.novoEstudo("EXECUCAO");
        Participacao outra = cenario.novaParticipacao(outroEstudo, participacao.conta(), "ATIVO");
        UUID prevista = visitaPrevista(outroEstudo, "Retorno em outro estudo", 14, 1, 60);

        conferirConflito(agendar(outra.id(), prevista, inicio.plusMinutes(30)));
        conferirSemNovoAgendamento();
        assertThat(contarAgendamentos(outra.id())).isZero();
    }

    @Test
    @DisplayName("RQ-T183-04: participações distintas sem conta podem ocupar o mesmo horário")
    void pessoasSemContaNaoConflitam() throws Exception {
        Participacao outra = cenario.novaParticipacao(participacao.estudoId());
        desvincularContas(participacao, outra);

        ResultActions resposta = agendar(outra.id(), retornoPrevisto, inicio);
        resposta.andExpect(jsonPath("$.participacaoId").value(outra.id().toString()));
        conferirAgendamentoCriado(resposta, inicio);

        assertThat(contarAgendamentos(outra.id())).isEqualTo(1);
        assertThat(contarAgendamentos()).isEqualTo(1);
        conferirHorario(primeiraId, inicio);
    }

    @Test
    @DisplayName("RQ-T183-04: sem conta, o conflito da própria participação ainda bloqueia")
    void semContaMesmaParticipacaoConflita() throws Exception {
        desvincularContas(participacao);

        conferirConflito(agendar(retornoPrevisto, inicio.plusMinutes(30)));
        conferirSemNovoAgendamento();
    }

    @Test
    @DisplayName("RQ-T183-05: reagendamento aceita sobreposição com o próprio intervalo anterior")
    void reagendarSobreProprioHorario() throws Exception {
        LocalDateTime novoInicio = inicio.plusMinutes(30);
        String corpo = mvc.perform(put("/api/visitas-agendadas/{id}", primeiraId)
                .header("Authorization", coordenador)
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpoHorario(novoInicio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(primeiraId.toString()))
                .andExpect(jsonPath("$.situacao").value("AGENDADA"))
                .andExpect(jsonPath("$.duracaoMinutos").value(90))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(OffsetDateTime.parse(JsonPath.<String>read(corpo, "$.dataHora")))
                .isEqualTo(novoInicio.atZone(clock.getZone()).toOffsetDateTime());
        assertThat(OffsetDateTime.parse(JsonPath.<String>read(corpo, "$.dataHoraTermino")))
                .isEqualTo(novoInicio.plusMinutes(90).atZone(clock.getZone()).toOffsetDateTime());

        entityManager.flush();
        entityManager.clear();
        conferirHorario(primeiraId, novoInicio);
        assertThat(jdbc.queryForObject("SELECT duracao_minutos FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                Integer.class, primeiraId.toString())).isEqualTo(90);
        assertThat(contarAgendamentos()).isEqualTo(1);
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
    @DisplayName("RQ-T183-06: atendimento com conflito mantém pedido pendente e visita intacta (T181)")
    void atenderComConflito() throws Exception {
        UUID retorno = criarAgendamento(retornoPrevisto, termino);
        UUID pedido = cenario.novaSolicitacao(participacao, "REAGENDAMENTO", retorno, "PENDENTE");
        Map<String, Object> visitaAntes = cenario.linhaDaVisita(retorno);
        Map<String, Object> pedidoAntes = linhaDoPedido(pedido);
        conferirConflito(mvc.perform(post("/api/solicitacoes/{id}/atendimento", pedido)
                .header("Authorization", coordenador)
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpoHorario(termino.minusMinutes(1)))));
        conferirHorarioOriginal(retorno);
        assertThat(jdbc.queryForObject("SELECT situacao FROM solicitacoes_participante WHERE id = CAST(? AS UUID)",
                String.class, pedido.toString())).isEqualTo("PENDENTE");
        assertThat(cenario.linhaDaVisita(retorno)).isEqualTo(visitaAntes);
        assertThat(linhaDoPedido(pedido)).isEqualTo(pedidoAntes);
    }

    private Map<String, Object> linhaDoPedido(UUID pedido) {
        return jdbc.queryForMap("SELECT * FROM solicitacoes_participante WHERE id = CAST(? AS UUID)",
                pedido.toString());
    }

    private void desvincularContas(Participacao... participacoes) {
        entityManager.flush();
        for (Participacao alvo : participacoes) {
            assertThat(jdbc.update("UPDATE candidatos SET usuario_id = NULL WHERE id = CAST(? AS UUID)",
                    alvo.candidatoId().toString())).isEqualTo(1);
        }
        entityManager.clear();
    }

    private void prepararSituacao(String situacao) {
        // RF12 permite agendar no dia atual; RF13 permite desfecho quando o dia agendado já chegou.
        // A inclusão mantém as duas visitas dentro das janelas de tolerância.
        LocalDate hoje = LocalDate.now(clock);
        inicio = hoje.atStartOfDay();
        termino = inicio.plusMinutes(90);
        entityManager.flush();
        jdbc.update("UPDATE participacoes SET data_inclusao = ? WHERE id = CAST(? AS UUID)",
                Date.valueOf(hoje.minusDays(14)), participacao.id().toString());
        jdbc.update("UPDATE visitas_agendadas SET data_hora_agendada = ?, situacao = ?, "
                + "data_hora_realizada = ?, motivo = ? WHERE id = CAST(? AS UUID)",
                Timestamp.valueOf(inicio), situacao,
                "REALIZADA".equals(situacao) ? Timestamp.valueOf(inicio) : null,
                "CANCELADA".equals(situacao) ? "Cancelamento fictício" : null, primeiraId.toString());
        // As consultas seguintes devem observar o estado do banco, não a entidade antes do desfecho.
        entityManager.clear();
    }

    private void conferirNovoAgendamento(ResultActions resposta, LocalDateTime novoInicio) throws Exception {
        conferirAgendamentoCriado(resposta, novoInicio);
        assertThat(contarAgendamentos()).isEqualTo(2);
        conferirHorario(primeiraId, inicio);
    }

    private void conferirAgendamentoCriado(ResultActions resposta, LocalDateTime novoInicio) throws Exception {
        String corpo = resposta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("AGENDADA"))
                .andExpect(jsonPath("$.duracaoMinutos").value(60))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String id = JsonPath.read(corpo, "$.id");
        assertThat(OffsetDateTime.parse(JsonPath.<String>read(corpo, "$.dataHora")))
                .isEqualTo(novoInicio.atZone(clock.getZone()).toOffsetDateTime());
        assertThat(OffsetDateTime.parse(JsonPath.<String>read(corpo, "$.dataHoraTermino")))
                .isEqualTo(novoInicio.plusMinutes(60).atZone(clock.getZone()).toOffsetDateTime());
        assertThat(jdbc.queryForObject("SELECT data_hora_agendada FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                Timestamp.class, id).toLocalDateTime()).isEqualTo(novoInicio);
        assertThat(jdbc.queryForObject("SELECT duracao_minutos FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                Integer.class, id)).isEqualTo(60);
    }

    private void conferirSemNovoAgendamento() {
        assertThat(contarAgendamentos()).isEqualTo(1);
        conferirHorario(primeiraId, inicio);
    }

    private int contarAgendamentos() {
        return contarAgendamentos(participacao.id());
    }

    private int contarAgendamentos(UUID participacaoId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM visitas_agendadas WHERE participacao_id = CAST(? AS UUID)",
                Integer.class, participacaoId.toString());
    }

    private UUID visitaPrevista(UUID estudo, String nome, int dia, int ordem, int duracao) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO visitas_planejadas (id, estudo_id, nome, dia_previsto, tolerancia, ordem, duracao_minutos) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, 3, ?, ?)",
                id.toString(), estudo.toString(), nome, dia, ordem, duracao);
        return id;
    }

    private ResultActions agendar(UUID prevista, LocalDateTime horario) throws Exception {
        return agendar(participacao.id(), prevista, horario);
    }

    private ResultActions agendar(UUID participacaoId, UUID prevista, LocalDateTime horario) throws Exception {
        return mvc.perform(post("/api/participacoes/{id}/visitas-agendadas", participacaoId)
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
        conferirHorario(retorno, termino);
    }

    private void conferirHorario(UUID visitaId, LocalDateTime esperado) {
        Timestamp horario = jdbc.queryForObject("SELECT data_hora_agendada FROM visitas_agendadas WHERE id = CAST(? AS UUID)",
                Timestamp.class, visitaId.toString());
        assertThat(horario.toLocalDateTime()).isEqualTo(esperado);
    }
}
