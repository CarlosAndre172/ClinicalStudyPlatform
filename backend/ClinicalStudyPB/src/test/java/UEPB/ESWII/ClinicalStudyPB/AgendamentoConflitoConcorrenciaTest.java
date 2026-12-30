package UEPB.ESWII.ClinicalStudyPB;

import static UEPB.ESWII.ClinicalStudyPB.support.DisparoSimultaneo.juntas;
import static UEPB.ESWII.ClinicalStudyPB.support.DisparoSimultaneo.ler;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioSolicitacao;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioSolicitacao.Participacao;
import UEPB.ESWII.ClinicalStudyPB.support.DisparoSimultaneo.RespostaHttp;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

/**
 * RF23 (T183): disputa de intervalos distintos pela API, com transações independentes.
 * O job PostgreSQL do CI exercita os bloqueios reais; a mesma suíte roda também no H2.
 * Não usa @Transactional: as requisições confirmam ou desfazem as próprias transações,
 * e cada cenário remove seus dados no fim do teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AgendamentoConflitoConcorrenciaTest {

    private record Horario(UUID id, UUID participacaoId, UUID previstaId, LocalDateTime inicio,
            int duracao, String situacao, long versao) {
        LocalDateTime termino() {
            return inicio.plusMinutes(duracao);
        }
    }

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private Clock clock;

    private CenarioSolicitacao cenario;
    private String token;
    private LocalDate dia;

    @BeforeEach
    void preparar() throws Exception {
        cenario = new CenarioSolicitacao(jdbc, clock);
        token = TokenDeTeste.bearer(mvc, TokenDeTeste.COORDENADOR);
        dia = LocalDate.now(clock).plusDays(4);
    }

    @AfterEach
    void limpar() {
        if (cenario != null) {
            cenario.limpar();
        }
    }

    @ParameterizedTest(name = "Conta vinculada: {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("RQ-T183-07: visitas previstas distintas disputam o horário da mesma participação")
    void mesmaParticipacao(boolean comConta) throws Exception {
        UUID estudo = cenario.novoEstudo("EXECUCAO");
        Participacao pessoa = comConta ? cenario.novaParticipacao(estudo)
                : cenario.novaParticipacaoSemConta(estudo);
        UUID anterior = prevista(pessoa, "Visita adjacente", 14, 60);
        UUID primeira = prevista(pessoa, "Triagem", 15, 90);
        UUID segunda = prevista(pessoa, "Retorno", 16, 45);

        UUID anteriorId = criarAgendamento(pessoa, anterior, dia.atTime(8, 0));
        List<RespostaHttp> respostas = juntas(2, i -> () -> i == 0
                ? agendar(pessoa, primeira, dia.atTime(9, 0))
                : agendar(pessoa, segunda, dia.atTime(9, 30)));

        conferirDisputaDeAgendamentos(respostas, anteriorId, primeira, segunda, pessoa, pessoa);
    }

    @Test
    @DisplayName("RQ-T183-08: a mesma conta não recebe horários sobrepostos em dois estudos")
    void mesmaContaEmEstudosDiferentes() throws Exception {
        Participacao pessoaA = cenario.novaParticipacao(cenario.novoEstudo("EXECUCAO"));
        Participacao pessoaB = cenario.novaParticipacao(cenario.novoEstudo("EXECUCAO"), pessoaA.conta(), "ATIVO");
        UUID anterior = prevista(pessoaA, "Visita adjacente", 14, 60);
        UUID primeira = prevista(pessoaA, "Triagem", 15, 90);
        UUID segunda = prevista(pessoaB, "Retorno", 14, 45);

        UUID anteriorId = criarAgendamento(pessoaA, anterior, dia.atTime(8, 0));
        List<RespostaHttp> respostas = juntas(2, i -> () -> i == 0
                ? agendar(pessoaA, primeira, dia.atTime(9, 0))
                : agendar(pessoaB, segunda, dia.atTime(9, 30)));

        conferirDisputaDeAgendamentos(respostas, anteriorId, primeira, segunda, pessoaA, pessoaB);
    }

    @RepeatedTest(value = 50, name = "Rodada {currentRepetition}/{totalRepetitions}")
    @DisplayName("RQ-T183-09: agendar e reagendar simultaneamente sem sobreposição ou deadlock")
    void agendarEReagendar(RepetitionInfo repeticao) throws Exception {
        // 25 rodadas sem conta na mesma participação e 25 com conta em estudos distintos.
        boolean entreEstudos = repeticao.getCurrentRepetition() % 2 == 0;
        UUID estudo = cenario.novoEstudo("EXECUCAO");
        Participacao antiga = entreEstudos ? cenario.novaParticipacao(estudo)
                : cenario.novaParticipacaoSemConta(estudo);
        Participacao destino = entreEstudos
                ? cenario.novaParticipacao(cenario.novoEstudo("EXECUCAO"), antiga.conta(), "ATIVO")
                : antiga;

        UUID previstaAntiga = prevista(antiga, "Visita existente", 14, 90);
        UUID previstaNova = prevista(destino, "Novo agendamento", 15, 60);
        LocalDateTime original = dia.atTime(8, 0);
        LocalDateTime alvo = dia.atTime(11, 0);
        UUID existente = criarAgendamento(antiga, previstaAntiga, original);
        Map<String, Object> antes = cenario.linhaDaVisita(existente);

        List<RespostaHttp> respostas = juntas(2, i -> () -> i == 0
                ? agendar(destino, previstaNova, alvo)
                : reagendar(existente, alvo));

        RespostaHttp post = respostas.get(0);
        RespostaHttp put = respostas.get(1);
        List<Horario> gravados = horarios(antiga, destino);
        if (post.status() == 201) {
            assertThat(put.status()).as("reagendamento concorrente: %s", put.corpo()).isEqualTo(409);
            UUID ganhadora = conferirAgendamentoPersistido(post, gravados, destino, previstaNova, alvo, 60);
            conferirConflito(put, ganhadora);
            assertThat(cenario.linhaDaVisita(existente)).isEqualTo(antes);
            assertThat(gravados).hasSize(2);
        } else {
            assertThat(post.status()).as("agendamento concorrente: %s", post.corpo()).isEqualTo(409);
            assertThat(put.status()).as("reagendamento concorrente: %s", put.corpo()).isEqualTo(200);
            conferirConflito(post, existente);
            assertThat(conferirAgendamentoPersistido(put, gravados, antiga, previstaAntiga, alvo, 90))
                    .isEqualTo(existente);
            assertThat(gravados).singleElement().satisfies(horario ->
                    assertThat(horario.versao()).isEqualTo(((Number) antes.get("versao")).longValue() + 1));
        }
        conferirSemSobreposicao(gravados);
    }

    private UUID prevista(Participacao pessoa, String nome, int diaPrevisto, int duracao) {
        // Inclusão em hoje - 10: a tolerância de três dias permite as visitas no dia do teste.
        return cenario.novaVisitaPrevista(pessoa.estudoId(), nome, diaPrevisto, 3, diaPrevisto, duracao);
    }

    private RespostaHttp agendar(Participacao pessoa, UUID prevista, LocalDateTime horario) throws Exception {
        return ler(CenarioRecrutamento.agendar(mvc, token, pessoa.id().toString(),
                prevista.toString(), horario.toString()));
    }

    private RespostaHttp reagendar(UUID visitaId, LocalDateTime horario) throws Exception {
        return ler(mvc.perform(put("/api/visitas-agendadas/{id}", visitaId)
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"dataHora\":\"" + horario + "\"}")));
    }

    private UUID criarAgendamento(Participacao pessoa, UUID prevista, LocalDateTime horario) throws Exception {
        RespostaHttp resposta = agendar(pessoa, prevista, horario);
        assertThat(resposta.status()).as("preparação: %s", resposta.corpo()).isEqualTo(201);
        return idDaVisita(resposta);
    }

    private void conferirDisputaDeAgendamentos(List<RespostaHttp> respostas, UUID anteriorId,
            UUID primeira, UUID segunda, Participacao pessoaA, Participacao pessoaB) {
        assertThat(respostas).as("exatamente um 201 e um 409; nenhum 5xx: %s", respostas)
                .extracting(RespostaHttp::status).containsExactlyInAnyOrder(201, 409);
        boolean primeiraVenceu = respostas.get(0).status() == 201;
        RespostaHttp sucesso = respostas.get(primeiraVenceu ? 0 : 1);
        RespostaHttp recusa = respostas.get(primeiraVenceu ? 1 : 0);
        List<Horario> gravados = horarios(pessoaA, pessoaB);

        UUID ganhadora = conferirAgendamentoPersistido(sucesso, gravados,
                primeiraVenceu ? pessoaA : pessoaB, primeiraVenceu ? primeira : segunda,
                primeiraVenceu ? dia.atTime(9, 0) : dia.atTime(9, 30),
                primeiraVenceu ? 90 : 45);
        conferirConflito(recusa, ganhadora);
        assertThat(gravados).extracting(Horario::id).containsExactlyInAnyOrder(anteriorId, ganhadora);
        assertThat(gravados.stream().filter(h -> h.id().equals(anteriorId)).findFirst().orElseThrow().inicio())
                .isEqualTo(dia.atTime(8, 0));
        conferirSemSobreposicao(gravados);
    }

    private static UUID idDaVisita(RespostaHttp resposta) {
        return UUID.fromString(JsonPath.<String>read(resposta.corpo(), "$.id"));
    }

    private static void conferirConflito(RespostaHttp resposta, UUID conflitaCom) {
        assertThat(resposta.status()).isEqualTo(409);
        assertThat(resposta.codigo()).isEqualTo("CONFLITO_DE_HORARIO");
        assertThat(JsonPath.<String>read(resposta.corpo(), "$.codigoRegra")).isEqualTo("CONFLITO_DE_HORARIO");
        assertThat(JsonPath.<String>read(resposta.corpo(), "$.detalhes.visitaAgendadaId"))
                .isEqualTo(conflitaCom.toString());
    }

    private static UUID conferirAgendamentoPersistido(RespostaHttp resposta, List<Horario> gravados,
            Participacao pessoa, UUID prevista, LocalDateTime inicio, int duracao) {
        UUID id = idDaVisita(resposta);
        Horario horario = gravados.stream().filter(h -> h.id().equals(id)).findFirst().orElseThrow();
        assertThat(horario.participacaoId()).isEqualTo(pessoa.id());
        assertThat(horario.previstaId()).isEqualTo(prevista);
        assertThat(horario.inicio()).isEqualTo(inicio);
        assertThat(horario.duracao()).isEqualTo(duracao);
        assertThat(horario.situacao()).isEqualTo("AGENDADA");
        assertThat(OffsetDateTime.parse(JsonPath.<String>read(resposta.corpo(), "$.dataHora")).toLocalDateTime())
                .isEqualTo(inicio);
        assertThat(OffsetDateTime.parse(JsonPath.<String>read(resposta.corpo(), "$.dataHoraTermino")).toLocalDateTime())
                .isEqualTo(inicio.plusMinutes(duracao));
        return id;
    }

    private List<Horario> horarios(Participacao... pessoas) {
        List<Horario> resultado = new ArrayList<>();
        for (UUID id : Arrays.stream(pessoas).map(Participacao::id).distinct().toList()) {
            resultado.addAll(jdbc.query("""
                    SELECT id, participacao_id, visita_planejada_id, data_hora_agendada,
                           duracao_minutos, situacao, versao
                    FROM visitas_agendadas
                    WHERE participacao_id = CAST(? AS UUID)
                    """, (rs, n) -> new Horario(rs.getObject("id", UUID.class),
                            rs.getObject("participacao_id", UUID.class),
                            rs.getObject("visita_planejada_id", UUID.class),
                            rs.getTimestamp("data_hora_agendada").toLocalDateTime(),
                            rs.getInt("duracao_minutos"), rs.getString("situacao"), rs.getLong("versao")),
                    id.toString()));
        }
        return resultado;
    }

    /** Verificação independente da regra de produção, sobre as linhas confirmadas no banco. */
    private static void conferirSemSobreposicao(List<Horario> gravados) {
        assertThat(gravados).allSatisfy(horario -> assertThat(horario.situacao()).isEqualTo("AGENDADA"));
        for (int i = 0; i < gravados.size(); i++) {
            for (int j = i + 1; j < gravados.size(); j++) {
                Horario a = gravados.get(i);
                Horario b = gravados.get(j);
                assertThat(a.inicio().isBefore(b.termino()) && b.inicio().isBefore(a.termino()))
                        .as("intervalos persistidos de %s e %s não se sobrepõem", a.id(), b.id()).isFalse();
            }
        }
    }
}
