package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelNoEstudo;
import UEPB.ESWII.ClinicalStudyPB.security.AcessoNegadoException;
import UEPB.ESWII.ClinicalStudyPB.security.AutorizacaoPorEstudo;
import UEPB.ESWII.ClinicalStudyPB.security.Operacao;
import UEPB.ESWII.ClinicalStudyPB.service.RecursoNaoEncontradoException;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioVisitaAgendada;

/**
 * T172 (Sprint 5, PBI-33, RF31): a camada 2 da autorização, com banco. Cada caso monta a conta no
 * {@code SecurityContext} como o filtro do JWT faria (nome = id da conta, authority {@code ROLE_<perfil>}).
 */
@SpringBootTest
@Transactional
class AutorizacaoPorEstudoTest {

    private static final UUID ADMIN = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID COORDENADOR = UUID.fromString("33333333-3333-4333-8333-333333333333");
    private static final String SENHA = "$2a$10$SJRWKNMlegspfR9KsCXok.O/aW/G/jE.ygrRPv8wmEWtaULqxj5rG";

    @Autowired
    private AutorizacaoPorEstudo autorizacao;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID estudoA;
    private UUID estudoB;
    private UUID pesquisador;

    @BeforeEach
    void preparar() {
        estudoA = estudo("Estudo A (T172)");
        estudoB = estudo("Estudo B (T172)");
        pesquisador = conta("PESQUISADOR");
        vinculo(pesquisador, estudoA, "PESQUISADOR");
    }

    @AfterEach
    void limpar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("T176: sem autenticação, com nome que não é id de conta ou sem estudo, o papel é NENHUM (404)")
    void semContaValida() {
        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.NENHUM);
        assertThatThrownBy(() -> autorizacao.exigir(estudoA, Operacao.LER))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("nao-e-uuid", null,
                List.of(new SimpleGrantedAuthority("ROLE_PESQUISADOR"))));
        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.NENHUM);

        entrarComo(pesquisador, "PESQUISADOR");
        assertThat(autorizacao.papelDe(null)).isEqualTo(PapelNoEstudo.NENHUM);
        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.PESQUISADOR);
    }

    @ParameterizedTest
    @EnumSource(value = PapelNoEstudo.class, names = {"ADMINISTRADOR", "PARTICIPANTE", "NENHUM"})
    @DisplayName("T176: na matriz, administrador, participante e quem não tem papel não fazem nenhuma operação no estudo")
    void matrizSemOperacao(PapelNoEstudo papel) {
        for (Operacao operacao : Operacao.values()) {
            assertThat(AutorizacaoPorEstudo.permite(papel, operacao)).as(papel + " " + operacao).isFalse();
        }
    }

    @Test
    @DisplayName("Coordenador lê qualquer estudo e escreve recrutamento; não escreve planejamento, resultados nem decide (403)")
    void coordenador() {
        entrarComo(COORDENADOR, "COORDENADOR");

        assertThat(autorizacao.papelDe(estudoB)).isEqualTo(PapelNoEstudo.COORDENADOR);
        assertThatCode(() -> autorizacao.exigir(estudoB, Operacao.LER)).doesNotThrowAnyException();
        assertThatCode(() -> autorizacao.exigir(estudoB, Operacao.ESCREVER_RECRUTAMENTO)).doesNotThrowAnyException();
        for (Operacao op : List.of(Operacao.ESCREVER_PLANEJAMENTO, Operacao.ESCREVER_RESULTADOS,
                Operacao.DECIDIR_REAGENDAMENTO)) {
            assertThatThrownBy(() -> autorizacao.exigir(estudoB, op)).as(op.name())
                    .isInstanceOf(AcessoNegadoException.class);
        }
        assertThat(autorizacao.estudosLegiveis()).isNull();
    }

    @Test
    @DisplayName("Pesquisador com vínculo lê e escreve planejamento, resultados e decisões; recrutamento dá 403")
    void pesquisadorComVinculo() {
        entrarComo(pesquisador, "PESQUISADOR");

        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.PESQUISADOR);
        for (Operacao op : List.of(Operacao.LER, Operacao.ESCREVER_PLANEJAMENTO, Operacao.ESCREVER_RESULTADOS,
                Operacao.DECIDIR_REAGENDAMENTO)) {
            assertThatCode(() -> autorizacao.exigir(estudoA, op)).as(op.name()).doesNotThrowAnyException();
        }
        assertThatThrownBy(() -> autorizacao.exigir(estudoA, Operacao.ESCREVER_RECRUTAMENTO))
                .isInstanceOf(AcessoNegadoException.class);
        assertThat(autorizacao.estudosLegiveis()).containsExactly(estudoA);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Operacao.class)
    @DisplayName("Pesquisador sem vínculo recebe 404 com a mensagem de estudo inexistente, em leitura e em escrita")
    void pesquisadorSemVinculo(Operacao op) {
        entrarComo(pesquisador, "PESQUISADOR");

        assertThat(autorizacao.papelDe(estudoB)).isEqualTo(PapelNoEstudo.NENHUM);
        assertThatThrownBy(() -> autorizacao.exigir(estudoB, op))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Estudo não encontrado: " + estudoB);
        UUID inexistente = UUID.randomUUID();
        assertThatThrownBy(() -> autorizacao.exigir(inexistente, op))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Estudo não encontrado: " + inexistente);
    }

    @Test
    @DisplayName("Conta de dois papéis: pesquisadora em A e sem acesso a B pela API de estudos (404); tem vínculo de participante")
    void contaComDoisPapeis() {
        vinculo(pesquisador, estudoB, "PARTICIPANTE");
        entrarComo(pesquisador, "PESQUISADOR");

        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.PESQUISADOR);
        assertThat(autorizacao.papelDe(estudoB)).isEqualTo(PapelNoEstudo.PARTICIPANTE);
        assertThatCode(() -> autorizacao.exigir(estudoA, Operacao.ESCREVER_PLANEJAMENTO)).doesNotThrowAnyException();
        assertThatThrownBy(() -> autorizacao.exigir(estudoB, Operacao.LER))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(autorizacao.temVinculoDeParticipante()).isTrue();
        assertThat(autorizacao.estudosLegiveis()).containsExactly(estudoA);
    }

    @Test
    @DisplayName("Vínculo removido deixa de valer na chamada seguinte, com a mesma autenticação (sem cache)")
    void vinculoRemovidoValeNaHora() {
        entrarComo(pesquisador, "PESQUISADOR");
        assertThatCode(() -> autorizacao.exigir(estudoA, Operacao.LER)).doesNotThrowAnyException();

        jdbc.update("DELETE FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID)", pesquisador.toString());

        assertThatThrownBy(() -> autorizacao.exigir(estudoA, Operacao.LER))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(autorizacao.estudosLegiveis()).isEmpty();
    }

    @Test
    @DisplayName("Administrador não tem papel nos estudos (403) e participante sem vínculo não lê estudo (404)")
    void administradorEParticipante() {
        entrarComo(ADMIN, "ADMINISTRADOR");
        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.ADMINISTRADOR);
        assertThatThrownBy(() -> autorizacao.exigir(estudoA, Operacao.LER)).isInstanceOf(AcessoNegadoException.class);
        assertThat(autorizacao.estudosLegiveis()).isEmpty();

        UUID participante = conta("PARTICIPANTE");
        entrarComo(participante, "PARTICIPANTE");
        assertThat(autorizacao.temVinculoDeParticipante()).isFalse();
        assertThatThrownBy(() -> autorizacao.exigir(estudoA, Operacao.LER))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        vinculo(participante, estudoA, "PARTICIPANTE");
        assertThat(autorizacao.temVinculoDeParticipante()).isTrue();
        assertThat(autorizacao.papelDe(estudoA)).isEqualTo(PapelNoEstudo.PARTICIPANTE);
    }

    @Test
    @DisplayName("estudoDe... devolve o estudo do filho por projeção e dá 404 para filho inexistente")
    void estudoDosFilhos() {
        var ids = CenarioVisitaAgendada.criar(jdbc);
        UUID estudoSeed = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa");
        UUID visitaAgendada = CenarioVisitaAgendada.inserirVisitaAgendada(jdbc, ids, ids.visita(), "AGENDADA", null, null);
        UUID acao = CenarioVisitaAgendada.inserirAcao(jdbc, ids.visita(), "Pressão (T172)", "AVALIACAO_CLINICA");
        UUID criterio = UUID.randomUUID();
        jdbc.update("INSERT INTO criterios (id, estudo_id, tipo, titulo, descricao) VALUES (CAST(? AS UUID), "
                + "CAST(? AS UUID), 'EXCLUSAO', 'Critério T172', 'Descricao ficticia')", criterio.toString(), estudoB.toString());
        UUID candidato = jdbc.queryForObject("SELECT candidato_id FROM participacoes WHERE id = CAST(? AS UUID)",
                UUID.class, ids.participacao().toString());

        assertThat(autorizacao.estudoDaParticipacao(ids.participacao())).isEqualTo(estudoSeed);
        assertThat(autorizacao.estudoDoCandidato(candidato)).isEqualTo(estudoSeed);
        assertThat(autorizacao.estudoDaVisitaPrevista(ids.visita())).isEqualTo(estudoSeed);
        assertThat(autorizacao.estudoDaVisitaAgendada(visitaAgendada)).isEqualTo(estudoSeed);
        assertThat(autorizacao.estudoDaAtividade(acao)).isEqualTo(estudoSeed);
        assertThat(autorizacao.estudoDoCriterio(criterio)).isEqualTo(estudoB);

        UUID x = UUID.randomUUID();
        assertThatThrownBy(() -> autorizacao.estudoDaParticipacao(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDoCandidato(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDaVisitaAgendada(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDaSolicitacao(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDaVisitaPrevista(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDaAtividade(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDoCriterio(x)).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> autorizacao.estudoDoCriterio(null)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    private static void entrarComo(UUID conta, String perfil) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(conta.toString(),
                null, List.of(new SimpleGrantedAuthority("ROLE_" + perfil))));
    }

    private UUID conta(String perfil) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), ?, ?, ?, ?, TRUE)",
                id.toString(), "Conta T172 " + perfil, "t172-" + id + "@clinicalstudy.test", SENHA, perfil);
        return id;
    }

    private UUID estudo(String titulo) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, limite_participantes) "
                + "VALUES (CAST(? AS UUID), ?, 'Objetivo ficticio', CAST(? AS UUID), 10)", id.toString(), titulo,
                "22222222-2222-4222-8222-222222222222");
        return id;
    }

    private void vinculo(UUID conta, UUID estudo, String papel) {
        jdbc.update("INSERT INTO vinculos_estudo (id, usuario_id, estudo_id, papel, criado_em) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), ?, CURRENT_TIMESTAMP)",
                UUID.randomUUID().toString(), conta.toString(), estudo.toString(), papel);
    }
}
