package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import UEPB.ESWII.ClinicalStudyPB.ContratoOpenApiSprint4Test.Operacao;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.ErroResponse;
import UEPB.ESWII.ClinicalStudyPB.support.ContratoOpenApi;

/**
 * T125 (RQ-T125-10): o que a aplicação publica em {@code /v3/api-docs} (o Swagger, escrito pelas anotações do
 * controller) bate com o catálogo do contrato da Sprint 4 ({@code openapi-sprint4.yaml}). O {@code
 * ContratoOpenApiSprint4Test} compara o YAML com o catálogo e os caminhos com a API; faltava comparar as
 * <b>respostas documentadas no código</b> com o YAML. Sem as {@code @ApiResponses}, o Swagger só mostraria o 200.
 *
 * <p>Um PBI novo acrescenta a operação ao catálogo e este teste a cobre sem mudança.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class SwaggerSprint4Test {

    @Autowired
    private MockMvc mockMvc;

    private static JsonNode documento;

    @BeforeAll
    static void lerOSwagger(@Autowired MockMvc mockMvc) throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
        documento = new ObjectMapper().readTree(json);
    }

    /**
     * Apenas as operações já publicadas pela API ({@code pendenteAte == null}). As operações futuras do contrato
     * entram aqui automaticamente assim que a task do controller remove a marca {@code pendenteAte}.
     */
    private static final java.util.List<Operacao> CATALOGO = ContratoOpenApiSprint4Test.CATALOGO.stream()
            .filter(operacao -> operacao.pendenteAte() == null)
            .toList();

    private static JsonNode operacao(Operacao esperada) {
        String[] partes = esperada.assinatura().split(" ", 2);
        return documento.get("paths").get(partes[1]).get(partes[0].toLowerCase());
    }

    private static Set<String> nomes(Iterator<String> iterador) {
        Set<String> nomes = new TreeSet<>();
        iterador.forEachRemaining(nomes::add);
        return nomes;
    }

    @ParameterizedTest(name = "T125 RQ-10 (CT-20): Swagger de {0} declara as mesmas respostas do contrato")
    @FieldSource("CATALOGO")
    void respostasDoSwaggerSaoAsDoContrato(Operacao esperada) {
        Set<String> doContrato = new TreeSet<>(esperada.erros());
        doContrato.add(esperada.sucesso());

        assertThat(nomes(operacao(esperada).get("responses").fieldNames())).isEqualTo(doContrato);
    }

    @ParameterizedTest(name = "T125 RQ-10 (CT-20): Swagger de {0} devolve o schema de sucesso do contrato")
    @FieldSource("CATALOGO")
    void schemaDeSucessoDoSwagger(Operacao esperada) {
        JsonNode conteudo = operacao(esperada).get("responses").get(esperada.sucesso()).get("content");
        if ("string".equals(esperada.schema())) {
            // T153: as exportações CSV devolvem um arquivo de texto, sem $ref (operações 13 e 14)
            assertThat(conteudo.get("text/csv").get("schema").get("type").asText()).isEqualTo("string");
            return;
        }
        JsonNode schema = conteudo.get("*/*").get("schema");
        boolean lista = esperada.schema().endsWith("[]");
        JsonNode alvo = lista ? schema.get("items") : schema;

        assertThat(schema.has("type") ? schema.get("type").asText() : "").isEqualTo(lista ? "array" : "");
        assertThat(alvo.get("$ref").asText()).endsWith("/" + esperada.schema().replace("[]", ""));
    }

    @ParameterizedTest(name = "T125 RQ-10 (CT-20): Swagger de {0} descreve os códigos de regra na ordem do contrato")
    @FieldSource("CATALOGO")
    void descricaoDoSwaggerTemOsCodigosNaOrdem(Operacao esperada) {
        String descricao = operacao(esperada).get("description").asText();
        int anterior = -1;
        for (String codigo : esperada.codigosNaOrdem()) {
            int posicao = descricao.indexOf("`" + codigo + "`");
            assertThat(posicao).as(codigo + " na descrição do Swagger, depois do código anterior")
                    .isGreaterThan(anterior);
            anterior = posicao;
        }
    }

    @Test
    @DisplayName("T181: Swagger e YAML publicam duração, término e detalhes opcionais do erro")
    void swaggerTemOsCamposDoRf23() {
        ContratoOpenApi contrato = new ContratoOpenApi(Path.of("..", "..", "docs", "api", "openapi-sprint3.yaml"));
        JsonNode schemas = documento.path("components").path("schemas");
        for (String nome : List.of("VisitaAgendadaResponse", "AgendaItemResponse", "VisitaDoParticipanteResponse",
                "MinhaVisitaResponse", "VisitaDoHistorico")) {
            JsonNode schema = schemas.path(nome);
            JsonNode campos = schema.path("properties");
            assertThat(nomes(campos.fieldNames())).as(nome).isEqualTo(contrato.campos(nome).keySet());
            assertThat(campos.path("duracaoMinutos").path("type").asText()).isEqualTo("integer");
            assertThat(campos.path("dataHoraTermino").path("format").asText()).isEqualTo("date-time");
            assertThat(schema.path("required").toString()).contains("\"duracaoMinutos\"", "\"dataHoraTermino\"");
            boolean admiteNaoAgendada = nome.equals("VisitaDoParticipanteResponse") || nome.equals("VisitaDoHistorico");
            JsonNode termino = campos.path("dataHoraTermino");
            boolean aceitaNulo = termino.path("nullable").asBoolean()
                    || (termino.path("type").isArray() && termino.path("type").toString().contains("\"null\""));
            assertThat(aceitaNulo).isEqualTo(admiteNaoAgendada);
        }

        JsonNode erro = schemas.path("Erro");
        Set<String> camposDoDto = new TreeSet<>();
        Arrays.stream(ErroResponse.class.getRecordComponents()).forEach(c -> camposDoDto.add(c.getName()));
        assertThat(nomes(erro.path("properties").fieldNames())).isEqualTo(camposDoDto);
        assertThat(contrato.campos("Erro").keySet()).isEqualTo(camposDoDto);
        JsonNode detalhes = erro.path("properties").path("detalhes");
        assertThat(detalhes.path("type").asText()).isEqualTo("object");
        assertThat(detalhes.path("additionalProperties").isBoolean()).isTrue();
        assertThat(detalhes.path("additionalProperties").asBoolean()).isTrue();
        assertThat(erro.path("required").toString()).doesNotContain("\"detalhes\"");
        assertThat(contrato.obrigatorios("Erro")).doesNotContain("detalhes");
    }

    @SuppressWarnings("unchecked")
    @Test
    @DisplayName("T181: agendar, reagendar e atender documentam o mesmo 409 com dados autorizados")
    void swaggerDocumentaConflitoDeHorario() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        for (String assinatura : List.of("POST /api/participacoes/{participacaoId}/visitas-agendadas",
                "PUT /api/visitas-agendadas/{visitaAgendadaId}",
                "POST /api/solicitacoes/{solicitacaoId}/atendimento")) {
            String[] partes = assinatura.split(" ", 2);
            String arquivo = assinatura.contains("/solicitacoes/") ? "openapi-sprint4.yaml" : "openapi-sprint3.yaml";
            ContratoOpenApi contrato = new ContratoOpenApi(Path.of("..", "..", "docs", "api", arquivo));
            JsonNode respostaSwagger = documento.path("paths").path(partes[1]).path(partes[0].toLowerCase())
                    .path("responses").path("409");
            assertThat(respostaSwagger.path("description").asText()).contains("CONFLITO_DE_HORARIO", "sem detalhes");
            Map<String, Object> respostaYaml = contrato.resposta(assinatura, "409");
            assertThat((String) respostaYaml.get("description")).contains("CONFLITO_DE_HORARIO", "sem detalhes");

            JsonNode conteudo = respostaSwagger.path("content").path("application/json");
            assertThat(conteudo.path("schema").path("$ref").asText()).isEqualTo("#/components/schemas/Erro");
            JsonNode exemploSwagger = conteudo.path("examples").path("CONFLITO_DE_HORARIO").path("value");
            if (exemploSwagger.isTextual()) {
                exemploSwagger = mapper.readTree(exemploSwagger.asText());
            }
            Map<String, Object> conteudoYaml = (Map<String, Object>) respostaYaml.get("content");
            Map<String, Object> jsonYaml = (Map<String, Object>) conteudoYaml.get("application/json");
            JsonNode exemploYaml = mapper.valueToTree(jsonYaml.get("example"));
            assertThat(exemploSwagger).as(assinatura).isEqualTo(exemploYaml);
            assertThat(exemploYaml.path("codigoRegra").asText()).isEqualTo("CONFLITO_DE_HORARIO");
            assertThat(nomes(exemploYaml.path("detalhes").fieldNames())).containsExactlyInAnyOrder(
                    "visitaAgendadaId", "visitaNome", "estudoTitulo", "dataHora", "dataHoraTermino");
        }
    }

    @ParameterizedTest(name = "T125 RQ-10 (CT-20): Swagger de {0} não recebe id de participante")
    @FieldSource("CATALOGO")
    void swaggerNaoRecebeIdDeParticipante(Operacao esperada) {
        JsonNode parametros = operacao(esperada).get("parameters");
        if (parametros != null) {
            parametros.forEach(p -> assertThat(p.get("name").asText())
                    .doesNotContain("participanteId", "participacaoId", "usuarioId"));
        }
    }
}
