package UEPB.ESWII.ClinicalStudyPB;

import static UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento.enviar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

/**
 * T174 (RQ-T174-01 a 07): endpoints dos vínculos por estudo com o banco e tokens reais: 200/201/204, 400, 401, 403
 * (coordenador e pesquisador tentando gerir), 404 e 409, e o vínculo PARTICIPANTE que nasce da conta do participante.
 * A remoção simultânea fica no {@link VinculoEstudoServiceTest} (sem {@code @Transactional}).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VinculoEndpointTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    private String administrador;
    private String coordenador;
    private String pesquisador;
    private String participante;

    @BeforeEach
    void entrar() throws Exception {
        administrador = TokenDeTeste.bearer(mvc, TokenDeTeste.ADMIN);
        coordenador = TokenDeTeste.bearer(mvc, TokenDeTeste.COORDENADOR);
        pesquisador = TokenDeTeste.bearer(mvc, TokenDeTeste.PESQUISADOR);
        participante = TokenDeTeste.bearer(mvc, TokenDeTeste.PARTICIPANTE);
    }

    // ---- cenário ----

    private UUID conta(String perfil, boolean ativa) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), ?, ?, 'x', ?, ?)",
                id.toString(), "Conta T174 " + id.toString().substring(0, 8), "t174." + id + "@clinicalstudy.test",
                perfil, ativa);
        return id;
    }

    private UUID estudo() {
        UUID estudo = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, data_inicio, data_fim, "
                + "limite_participantes, status) SELECT CAST(? AS UUID), 'Estudo T174 HTTP', 'Objetivo.', id, "
                + "DATE '2026-11-01', DATE '2027-05-01', 6, 'RECRUTAMENTO' FROM usuarios "
                + "WHERE email = 'pesquisador@clinicalstudy.test'", estudo.toString());
        CenarioRecrutamento.comVinculoDoResponsavel(jdbc, estudo);
        return estudo;
    }

    private UUID seed(String email) {
        return jdbc.queryForObject("SELECT id FROM usuarios WHERE email = ?", UUID.class, email);
    }

    private UUID vinculoDe(UUID conta, UUID estudo) {
        return jdbc.queryForObject("SELECT id FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID) "
                + "AND estudo_id = CAST(? AS UUID)", UUID.class, conta.toString(), estudo.toString());
    }

    private UUID participacao(UUID estudo, String codigo) {
        UUID candidato = UUID.randomUUID();
        UUID participacao = UUID.randomUUID();
        jdbc.update("INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, situacao) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, DATE '1990-01-01', 'INCLUIDO')",
                candidato.toString(), estudo.toString(), codigo, "Pessoa " + codigo + " (Ficticia)");
        jdbc.update("INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), CURRENT_DATE, CAST(? AS UUID))",
                participacao.toString(), candidato.toString(), estudo.toString(),
                seed(TokenDeTeste.COORDENADOR).toString());
        return participacao;
    }

    private static String url(UUID usuario) {
        return "/api/usuarios/" + usuario + "/vinculos";
    }

    private static String corpo(UUID estudo, String papel) {
        return "{\"estudoId\":\"" + estudo + "\",\"papel\":\"" + papel + "\"}";
    }

    // ---- caminho feliz ----

    @Test
    @DisplayName("201 + Location, 200 na conta e no estudo e 204 na remoção; nunca senha ou hash")
    void caminhoFeliz() throws Exception {
        UUID estudo = estudo();
        UUID pesquisadora = conta("PESQUISADOR", true);

        String json = enviar(mvc, "POST", url(pesquisadora), administrador, corpo(estudo, "PESQUISADOR"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/vinculos/")))
                .andExpect(jsonPath("$.papel").value("PESQUISADOR"))
                .andExpect(jsonPath("$.estudoTitulo").value("Estudo T174 HTTP"))
                .andExpect(jsonPath("$.criadoPorNome").isNotEmpty())
                .andExpect(content().string(not(containsString("senha"))))
                .andReturn().getResponse().getContentAsString();
        String vinculo = JsonPath.read(json, "$.id");

        enviar(mvc, "GET", url(pesquisadora), administrador, null).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(vinculo))
                .andExpect(content().string(not(containsString("senha"))));
        enviar(mvc, "GET", "/api/estudos/" + estudo + "/vinculos", coordenador, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        enviar(mvc, "DELETE", "/api/vinculos/" + vinculo, administrador, null).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        enviar(mvc, "GET", url(pesquisadora), administrador, null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("RQ-T174-07: a lista do estudo vem por papel e nome, e o e-mail do participante fica nulo")
    void listaDoEstudoOrdenadaSemEmailDoParticipante() throws Exception {
        UUID estudo = estudo();
        UUID participanteConta = conta("PARTICIPANTE", true);
        enviar(mvc, "PUT", "/api/participacoes/" + participacao(estudo, "T174-H1") + "/conta", coordenador,
                "{\"usuarioId\":\"" + participanteConta + "\"}").andExpect(status().isOk());

        enviar(mvc, "GET", "/api/estudos/" + estudo + "/vinculos", pesquisador, null).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].papel").value("PESQUISADOR"))
                .andExpect(jsonPath("$[0].usuarioEmail").value(TokenDeTeste.PESQUISADOR))
                .andExpect(jsonPath("$[1].papel").value("PARTICIPANTE"))
                .andExpect(jsonPath("$[1].usuarioId").value(participanteConta.toString()))
                .andExpect(jsonPath("$[1].usuarioEmail").doesNotExist());
    }

    // ---- 400, 401, 403, 404 ----

    @Test
    @DisplayName("400: corpo sem estudo ou sem papel")
    void corpoInvalido() throws Exception {
        UUID pesquisadora = conta("PESQUISADOR", true);

        enviar(mvc, "POST", url(pesquisadora), administrador, "{\"papel\":\"PESQUISADOR\"}")
                .andExpect(status().isBadRequest());
        enviar(mvc, "POST", url(pesquisadora), administrador, "{\"estudoId\":\"" + estudo() + "\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("401: sem token, as quatro operações recusam")
    void semToken() throws Exception {
        UUID id = UUID.randomUUID();
        enviar(mvc, "GET", url(id), null, null).andExpect(status().isUnauthorized());
        enviar(mvc, "POST", url(id), null, corpo(id, "PESQUISADOR")).andExpect(status().isUnauthorized());
        enviar(mvc, "DELETE", "/api/vinculos/" + id, null, null).andExpect(status().isUnauthorized());
        enviar(mvc, "GET", "/api/estudos/" + id + "/vinculos", null, null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("403: coordenador, pesquisador e participante não gerem vínculos; nada é gravado")
    void soOAdministradorGere() throws Exception {
        UUID estudo = estudo();
        UUID pesquisadora = conta("PESQUISADOR", true);
        UUID vinculo = vinculoDe(seed(TokenDeTeste.PESQUISADOR), estudo);

        for (String token : List.of(coordenador, pesquisador, participante)) {
            enviar(mvc, "GET", url(pesquisadora), token, null).andExpect(status().isForbidden());
            enviar(mvc, "POST", url(pesquisadora), token, corpo(estudo, "PESQUISADOR"))
                    .andExpect(status().isForbidden());
            enviar(mvc, "DELETE", "/api/vinculos/" + vinculo, token, null).andExpect(status().isForbidden());
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID)",
                Integer.class, pesquisadora.toString())).isZero();
    }

    @Test
    @DisplayName("Ficha do estudo: administrador e participante 403; pesquisador sem vínculo 404; estudo inexistente 404")
    void leituraDoEstudo() throws Exception {
        UUID estudo = estudo();
        UUID semOResponsavelSeed = estudo();
        UUID outra = conta("PESQUISADOR", true);
        enviar(mvc, "POST", url(outra), administrador, corpo(semOResponsavelSeed, "PESQUISADOR"))
                .andExpect(status().isCreated());
        enviar(mvc, "DELETE", "/api/vinculos/" + vinculoDe(seed(TokenDeTeste.PESQUISADOR), semOResponsavelSeed),
                administrador, null).andExpect(status().isNoContent());

        enviar(mvc, "GET", "/api/estudos/" + estudo + "/vinculos", administrador, null).andExpect(status().isForbidden());
        enviar(mvc, "GET", "/api/estudos/" + estudo + "/vinculos", participante, null).andExpect(status().isForbidden());
        enviar(mvc, "GET", "/api/estudos/" + semOResponsavelSeed + "/vinculos", pesquisador, null)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Estudo não encontrado: " + semOResponsavelSeed));
        enviar(mvc, "GET", "/api/estudos/" + UUID.randomUUID() + "/vinculos", coordenador, null)
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("404: conta, estudo ou vínculo inexistente")
    void inexistentes() throws Exception {
        UUID estudo = estudo();
        enviar(mvc, "GET", url(UUID.randomUUID()), administrador, null).andExpect(status().isNotFound());
        enviar(mvc, "POST", url(UUID.randomUUID()), administrador, corpo(estudo, "PESQUISADOR"))
                .andExpect(status().isNotFound());
        enviar(mvc, "POST", url(conta("PESQUISADOR", true)), administrador, corpo(UUID.randomUUID(), "PESQUISADOR"))
                .andExpect(status().isNotFound());
        enviar(mvc, "DELETE", "/api/vinculos/" + UUID.randomUUID(), administrador, null)
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value("RECURSO_NAO_ENCONTRADO"));
    }

    // ---- 409 ----

    @Test
    @DisplayName("409: cada código de regra da criação e da remoção")
    void conflitos() throws Exception {
        UUID estudo = estudo();
        UUID responsavel = seed(TokenDeTeste.PESQUISADOR);
        UUID participanteConta = conta("PARTICIPANTE", true);
        UUID doisPapeis = conta("PESQUISADOR", true);
        enviar(mvc, "PUT", "/api/participacoes/" + participacao(estudo, "T174-H2") + "/conta", coordenador,
                "{\"usuarioId\":\"" + doisPapeis + "\"}").andExpect(status().isOk());

        esperar409("POST", url(participanteConta), corpo(estudo, "PARTICIPANTE"), "PAPEL_NAO_GERENCIAVEL");
        esperar409("POST", url(participanteConta), corpo(estudo, "PESQUISADOR"), "PERFIL_INCOMPATIVEL_COM_O_PAPEL");
        esperar409("POST", url(conta("PESQUISADOR", false)), corpo(estudo, "PESQUISADOR"), "CONTA_INATIVA");
        esperar409("POST", url(responsavel), corpo(estudo, "PESQUISADOR"), "VINCULO_DUPLICADO");
        esperar409("POST", url(doisPapeis), corpo(estudo, "PESQUISADOR"), "PAPEL_CONFLITANTE_NO_ESTUDO");
        esperar409("DELETE", "/api/vinculos/" + vinculoDe(doisPapeis, estudo), null, "PAPEL_NAO_GERENCIAVEL");
        esperar409("DELETE", "/api/vinculos/" + vinculoDe(responsavel, estudo), null, "ULTIMO_PESQUISADOR_DO_ESTUDO");
    }

    private void esperar409(String metodo, String url, String corpo, String codigo) throws Exception {
        enviar(mvc, metodo, url, administrador, corpo).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(codigo));
    }

    // ---- conta do participante (RQ-T174-04 e 05) ----

    @Test
    @DisplayName("RQ-T174-04: o coordenador liga a conta de dois papéis; o vínculo PARTICIPANTE aparece para o admin")
    void contaDeDoisPapeisPeloCoordenador() throws Exception {
        UUID estudoA = estudo();
        UUID estudoB = estudo();
        UUID doisPapeis = conta("PESQUISADOR", true);
        enviar(mvc, "POST", url(doisPapeis), administrador, corpo(estudoA, "PESQUISADOR")).andExpect(status().isCreated());

        enviar(mvc, "PUT", "/api/participacoes/" + participacao(estudoB, "T174-H3") + "/conta", coordenador,
                "{\"usuarioId\":\"" + doisPapeis + "\"}").andExpect(status().isOk());
        enviar(mvc, "PUT", "/api/participacoes/" + participacao(estudoA, "T174-H4") + "/conta", coordenador,
                "{\"usuarioId\":\"" + doisPapeis + "\"}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("PAPEL_CONFLITANTE_NO_ESTUDO"));

        enviar(mvc, "GET", url(doisPapeis), administrador, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].papel").value("PESQUISADOR"))
                .andExpect(jsonPath("$[1].papel").value("PARTICIPANTE"))
                .andExpect(jsonPath("$[1].estudoId").value(estudoB.toString()))
                .andExpect(jsonPath("$[1].criadoPorNome").isNotEmpty());
    }

    @Test
    @DisplayName("RQ-T174-05: disponíveis com participacaoId inclui a conta pesquisadora livre e exclui quem já está no estudo")
    void disponiveisPorParticipacao() throws Exception {
        UUID estudo = estudo();
        UUID pesquisadoraLivre = conta("PESQUISADOR", true);
        UUID participacao = participacao(estudo, "T174-H5");

        String json = enviar(mvc, "GET", "/api/contas-participante/disponiveis?participacaoId=" + participacao,
                coordenador, null).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        List<String> ids = JsonPath.read(json, "$[*].usuarioId");

        assertThat(ids).contains(pesquisadoraLivre.toString())
                .doesNotContain(seed(TokenDeTeste.PESQUISADOR).toString(), seed(TokenDeTeste.COORDENADOR).toString());
        enviar(mvc, "GET", "/api/contas-participante/disponiveis?participacaoId=" + UUID.randomUUID(), coordenador,
                null).andExpect(status().isNotFound());
        enviar(mvc, "GET", "/api/contas-participante/disponiveis?participacaoId=" + participacao, pesquisador, null)
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Excluir conta com vínculo é recusado com mensagem (a FK é RESTRICT), nunca 500")
    void excluirContaComVinculo() throws Exception {
        UUID estudo = estudo();
        UUID pesquisadora = conta("PESQUISADOR", true);
        enviar(mvc, "POST", url(pesquisadora), administrador, corpo(estudo, "PESQUISADOR")).andExpect(status().isCreated());

        enviar(mvc, "DELETE", "/api/usuarios/" + pesquisadora, administrador, null)
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.erro", endsWith("Desative a conta")));
    }
}
