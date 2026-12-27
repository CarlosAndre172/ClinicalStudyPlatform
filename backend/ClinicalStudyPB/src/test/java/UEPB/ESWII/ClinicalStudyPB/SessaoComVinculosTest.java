package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento;
import UEPB.ESWII.ClinicalStudyPB.support.TokenDeTeste;

/**
 * T175 (RQ-T175-01 e 02): login e {@code GET /api/auth/me} devolvem o perfil global e os vínculos por estudo, por
 * título. Administrador e coordenador recebem lista vazia; a conta de dois papéis recebe os dois vínculos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SessaoComVinculosTest {

    private static final String SENHA = "Senha-T175-ok";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private PasswordEncoder encoder;

    private UUID conta(String perfil) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), ?, ?, ?, ?, true)",
                id.toString(), "Conta T175", email(id), encoder.encode(SENHA), perfil);
        return id;
    }

    private static String email(UUID id) {
        return "t175." + id + "@clinicalstudy.test";
    }

    private UUID estudo(String titulo) {
        UUID estudo = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, data_inicio, data_fim, "
                + "limite_participantes, status) SELECT CAST(? AS UUID), ?, 'Objetivo.', id, DATE '2026-11-01', "
                + "DATE '2027-05-01', 6, 'RECRUTAMENTO' FROM usuarios WHERE email = 'pesquisador@clinicalstudy.test'",
                estudo.toString(), titulo);
        CenarioRecrutamento.comVinculoDoResponsavel(jdbc, estudo);
        return estudo;
    }

    private String login(String email, String senha) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    @DisplayName("Conta de dois papéis: login e /me trazem PESQUISADOR no A e PARTICIPANTE no B, por título")
    void contaDeDoisPapeis() throws Exception {
        UUID estudoB = estudo("T175 Estudo B");
        UUID estudoA = estudo("T175 Estudo A");
        UUID doisPapeis = conta("PESQUISADOR");
        CenarioRecrutamento.comVinculo(jdbc, doisPapeis, estudoA, "PESQUISADOR");
        CenarioRecrutamento.comVinculo(jdbc, doisPapeis, estudoB, "PARTICIPANTE");

        String json = login(email(doisPapeis), SENHA);
        assertThat(JsonPath.<String>read(json, "$.perfil")).isEqualTo("PESQUISADOR");
        assertThat(JsonPath.<List<String>>read(json, "$.vinculos[*].estudoTitulo"))
                .containsExactly("T175 Estudo A", "T175 Estudo B");
        assertThat(JsonPath.<List<String>>read(json, "$.vinculos[*].papel")).containsExactly("PESQUISADOR", "PARTICIPANTE");
        assertThat(JsonPath.<List<String>>read(json, "$.vinculos[*].estudoId"))
                .containsExactly(estudoA.toString(), estudoB.toString());

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + JsonPath.read(json, "$.token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(doisPapeis.toString()))
                .andExpect(jsonPath("$.perfil").value("PESQUISADOR"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.vinculos.length()").value(2))
                .andExpect(jsonPath("$.vinculos[1].papel").value("PARTICIPANTE"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    @DisplayName("Conta sem vínculo (participante recém-criado) entra com vinculos: []")
    void contaSemVinculos() throws Exception {
        UUID nova = conta("PARTICIPANTE");

        String json = login(email(nova), SENHA);
        assertThat(JsonPath.<String>read(json, "$.perfil")).isEqualTo("PARTICIPANTE");
        assertThat(JsonPath.<List<?>>read(json, "$.vinculos")).isEmpty();
    }

    @Test
    @DisplayName("Administrador e coordenador: vínculos sempre vazios no /me (papel global)")
    void perfisGlobais() throws Exception {
        for (String email : List.of(TokenDeTeste.ADMIN, TokenDeTeste.COORDENADOR)) {
            mvc.perform(get("/api/auth/me").header("Authorization", TokenDeTeste.bearer(mvc, email)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.vinculos").isEmpty());
        }
    }

    @Test
    @DisplayName("Pesquisador e participante seed: o /me traz os vínculos que a migração criou")
    void contasSeed() throws Exception {
        UUID estudo = estudo("T175 Estudo do seed");
        mvc.perform(get("/api/auth/me").header("Authorization", TokenDeTeste.bearer(mvc, TokenDeTeste.PESQUISADOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vinculos[?(@.estudoId == '" + estudo + "')].papel").value("PESQUISADOR"));
        mvc.perform(get("/api/auth/me").header("Authorization", TokenDeTeste.bearer(mvc, TokenDeTeste.PARTICIPANTE)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("PARTICIPANTE"))
                .andExpect(jsonPath("$.vinculos").isArray());
    }
}
