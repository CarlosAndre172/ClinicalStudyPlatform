package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.LoginResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.MinhaSessaoResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoDaSessao;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoResponse;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.support.ContratoOpenApi;

/**
 * T174: contrato da Sprint 5 ({@code docs/api/openapi-sprint5.yaml}), pelo mesmo método do
 * {@link ContratoOpenApiSprint4Test}. Cada PBI acrescenta os seus caminhos no YAML, as entradas no {@link #CATALOGO} e
 * atualiza a contagem (convenções da Sprint 5, seção 2: 4, 6, 8, 9, 11 e 15).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ContratoOpenApiSprint5Test {

    private static final Path DOCS_API = Path.of("..", "..", "docs", "api");
    private static final ContratoOpenApi CONTRATO = new ContratoOpenApi(DOCS_API.resolve("openapi-sprint5.yaml"));

    /** Regex dos caminhos da Sprint 5 (convenções, seção 2). Os testes das Sprints 2 a 4 o excluem. */
    static final Pattern SPRINT5 = Pattern.compile(
            "^/api/(usuarios/\\{usuarioId}/vinculos|vinculos/\\{vinculoId}|estudos/\\{estudoId}/(vinculos|lista-espera(/.*)?)"
                    + "|visitas-agendadas/\\{visitaAgendadaId}/(historico-horarios|resultados/\\{acaoId}/correcoes)"
                    + "|solicitacoes/\\{solicitacaoId}/conflitos|visitas/\\{visitaId}/acoes/\\{acaoId}/definicao(/versoes)?)$");

    /** Operações que o PBI atual já deve ter (PBI-33: 4). */
    private static final int OPERACOES_ESPERADAS = 4;

    /**
     * @param assinatura     {@code "MÉTODO /caminho"}
     * @param sucesso        código HTTP de sucesso
     * @param schema         schema do corpo de sucesso; sufixo {@code []} para lista; {@code null} sem corpo (204)
     * @param corpo          schema do corpo da requisição; {@code null} sem corpo
     * @param erros          códigos HTTP de erro, e só eles
     * @param codigosNaOrdem códigos de regra, na ordem em que o serviço os verifica
     */
    record Operacao(String assinatura, String sucesso, String schema, String corpo, Set<String> erros,
            List<String> codigosNaOrdem) {

        @Override
        public String toString() {
            return assinatura;
        }
    }

    static final List<Operacao> CATALOGO = List.of(
            // PBI-33 (T174)
            new Operacao("GET /api/usuarios/{usuarioId}/vinculos", "200", "VinculoResponse[]", null,
                    Set.of("401", "403", "404"), List.of("RECURSO_NAO_ENCONTRADO")),
            new Operacao("POST /api/usuarios/{usuarioId}/vinculos", "201", "VinculoResponse", "VinculoRequest",
                    Set.of("400", "401", "403", "404", "409"),
                    List.of("RECURSO_NAO_ENCONTRADO", "PAPEL_NAO_GERENCIAVEL", "PERFIL_INCOMPATIVEL_COM_O_PAPEL",
                            "CONTA_INATIVA", "VINCULO_DUPLICADO", "PAPEL_CONFLITANTE_NO_ESTUDO")),
            new Operacao("DELETE /api/vinculos/{vinculoId}", "204", null, null, Set.of("401", "403", "404", "409"),
                    List.of("RECURSO_NAO_ENCONTRADO", "PAPEL_NAO_GERENCIAVEL", "ULTIMO_PESQUISADOR_DO_ESTUDO")),
            new Operacao("GET /api/estudos/{estudoId}/vinculos", "200", "VinculoResponse[]", null,
                    Set.of("401", "403", "404"), List.of("RECURSO_NAO_ENCONTRADO")));

    @Autowired
    private MockMvc mockMvc;

    private static Set<String> assinaturas(Stream<Operacao> operacoes) {
        return operacoes.map(Operacao::assinatura).collect(Collectors.toCollection(TreeSet::new));
    }

    private static String caminhoDe(String assinatura) {
        return assinatura.substring(assinatura.indexOf(' ') + 1);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapa(Object valor) {
        return (Map<String, Object>) valor;
    }

    private static Map<String, Object> json(Map<String, Object> corpo) {
        return mapa(mapa(corpo.get("content")).get("application/json"));
    }

    private static String referencia(String schema) {
        return "#/components/schemas/" + schema;
    }

    private static List<String> camposDoRecord(Class<? extends Record> tipo) {
        return Arrays.stream(tipo.getRecordComponents()).map(RecordComponent::getName).toList();
    }

    @Test
    @DisplayName("T174 RQ-01: o contrato tem exatamente as operações do catálogo, na contagem do PBI-33")
    void contratoTemExatamenteAsOperacoesDoCatalogo() {
        assertThat(CATALOGO).hasSize(OPERACOES_ESPERADAS);
        assertThat(CONTRATO.operacoes()).isEqualTo(assinaturas(CATALOGO.stream()));
    }

    @Test
    @DisplayName("T174 RQ-01: todo caminho do contrato está no regex da Sprint 5 e em nenhum das sprints anteriores")
    void caminhosDoContratoSaoSoDaSprint5() {
        assertThat(CONTRATO.operacoes()).isNotEmpty().allSatisfy(operacao -> {
            String caminho = caminhoDe(operacao);
            assertThat(SPRINT5.matcher(caminho).matches()).as(operacao + " no regex da Sprint 5").isTrue();
            assertThat(ContratoOpenApiSprint3Test.SPRINT3.matcher(caminho).matches()).as(operacao + " na Sprint 3")
                    .isFalse();
        });
    }

    @ParameterizedTest(name = "T174 RQ-01: {0} declara as respostas e o schema de sucesso previstos")
    @FieldSource("CATALOGO")
    void operacaoDeclaraAsRespostas(Operacao esperada) {
        Set<String> todas = new TreeSet<>(esperada.erros());
        todas.add(esperada.sucesso());
        assertThat(CONTRATO.respostas(esperada.assinatura())).isEqualTo(todas).contains("401", "403");

        Map<String, Object> sucesso = CONTRATO.resposta(esperada.assinatura(), esperada.sucesso());
        if (esperada.schema() == null) {
            assertThat(sucesso).as("204 sem corpo").doesNotContainKey("content");
            return;
        }
        Map<String, Object> schema = mapa(json(sucesso).get("schema"));
        if (esperada.schema().endsWith("[]")) {
            assertThat(schema.get("type")).isEqualTo("array");
            schema = mapa(schema.get("items"));
        }
        assertThat((String) schema.get("$ref")).endsWith(referencia(esperada.schema().replace("[]", "")));
    }

    @ParameterizedTest(name = "T174 RQ-01: {0} documenta os códigos na ordem e exemplifica cada erro")
    @FieldSource("CATALOGO")
    void operacaoDocumentaOsCodigosEOsExemplos(Operacao esperada) {
        String descricao = (String) CONTRATO.operacao(esperada.assinatura()).get("description");
        assertThat(descricao).as("descrição de " + esperada).isNotBlank();
        int anterior = -1;
        for (String codigo : esperada.codigosNaOrdem()) {
            int posicao = descricao.indexOf("`" + codigo + "`");
            assertThat(posicao).as(codigo + " descrito, e depois do código anterior").isGreaterThan(anterior);
            anterior = posicao;
        }
        for (String erro : esperada.erros()) {
            Map<String, Object> exemplo = mapa(json(CONTRATO.resposta(esperada.assinatura(), erro)).get("example"));
            assertThat(exemplo).as("exemplo do " + erro).isNotNull().containsKey("erro");
            if (erro.equals("409")) {
                assertThat(esperada.codigosNaOrdem()).as("codigo do exemplo do 409").contains((String) exemplo.get("codigo"));
            }
        }
    }

    @ParameterizedTest(name = "T174 RQ-01: {0} tem o corpo previsto")
    @FieldSource("CATALOGO")
    void corpoDaOperacao(Operacao esperada) {
        Map<String, Object> operacao = CONTRATO.operacao(esperada.assinatura());
        if (esperada.corpo() == null) {
            assertThat(operacao).doesNotContainKey("requestBody");
            return;
        }
        Map<String, Object> corpo = mapa(operacao.get("requestBody"));
        assertThat(corpo).containsEntry("required", true);
        assertThat(mapa(json(corpo).get("schema")).get("$ref")).isEqualTo(referencia(esperada.corpo()));
    }

    @Test
    @DisplayName("T174 RQ-01/07: VinculoRequest e VinculoResponse batem com os records; nenhum campo de senha")
    void dtosDosVinculosBatemComOsRecords() {
        assertThat(CONTRATO.campos("VinculoRequest").keySet()).containsExactlyElementsOf(camposDoRecord(VinculoRequest.class));
        assertThat(CONTRATO.obrigatorios("VinculoRequest")).containsExactlyInAnyOrder("estudoId", "papel");
        assertThat(mapa(CONTRATO.schema("VinculoRequest").get("example")).keySet())
                .containsExactlyInAnyOrder("estudoId", "papel");

        Map<String, Map<String, Object>> campos = CONTRATO.campos("VinculoResponse");
        assertThat(campos.keySet()).containsExactlyElementsOf(camposDoRecord(VinculoResponse.class));
        assertThat(campos.keySet()).noneMatch(campo -> campo.toLowerCase().contains("senha"));
        assertThat(CONTRATO.obrigatorios("VinculoResponse")).containsExactlyInAnyOrder("id", "usuarioId",
                "usuarioNome", "estudoId", "estudoTitulo", "papel", "criadoEm");
        assertThat(campos.entrySet()).filteredOn(c -> Boolean.TRUE.equals(c.getValue().get("nullable")))
                .extracting(Map.Entry::getKey).containsExactlyInAnyOrder("usuarioEmail", "criadoPorNome");
        assertThat(campos.get("criadoEm")).containsEntry("format", "date-time");
        assertThat(mapa(CONTRATO.schema("VinculoResponse").get("example")).keySet())
                .containsExactlyInAnyOrderElementsOf(camposDoRecord(VinculoResponse.class));
        assertThat(CONTRATO.schema("PapelVinculo").get("enum"))
                .isEqualTo(Arrays.stream(PapelVinculo.values()).map(Enum::name).toList());
    }

    @Test
    @DisplayName("T175 RQ-03: LoginResponse, MinhaSessaoResponse e VinculoDaSessao batem com os records")
    void dtosDaSessaoBatemComOsRecords() {
        Map<String, Class<? extends Record>> schemas = Map.of("LoginResponse", LoginResponse.class,
                "MinhaSessaoResponse", MinhaSessaoResponse.class, "VinculoDaSessao", VinculoDaSessao.class);
        schemas.forEach((schema, record) -> {
            assertThat(CONTRATO.campos(schema).keySet()).as(schema).containsExactlyElementsOf(camposDoRecord(record));
            assertThat(CONTRATO.obrigatorios(schema)).as("obrigatórios de " + schema)
                    .containsExactlyInAnyOrderElementsOf(camposDoRecord(record));
            assertThat(mapa(CONTRATO.schema(schema).get("example")).keySet()).as("exemplo de " + schema)
                    .containsExactlyInAnyOrderElementsOf(camposDoRecord(record));
        });
        assertThat(mapa(mapa(CONTRATO.campos("MinhaSessaoResponse").get("vinculos")).get("items")).get("$ref"))
                .isEqualTo(referencia("VinculoDaSessao"));
    }

    @Test
    @DisplayName("T174 RQ-01: OpenAPI 3 com bearerAuth, referências válidas e o mesmo schema de erro da Sprint 3")
    void formatoGeral() {
        assertThat((String) CONTRATO.raiz().get("openapi")).startsWith("3.");
        assertThat(CONTRATO.raiz().get("security")).isEqualTo(List.of(Map.of("bearerAuth", List.of())));
        assertThat(CONTRATO.referenciasQuebradas()).isEmpty();
        ContratoOpenApi sprint3 = new ContratoOpenApi(DOCS_API.resolve("openapi-sprint3.yaml"));
        assertThat(CONTRATO.schema("Erro")).isEqualTo(sprint3.schema("Erro"));
    }

    @Test
    @DisplayName("T174 RQ-01: todo endpoint da Sprint 5 que a API publicar está no contrato")
    void apiNaoTemEndpointDaSprint5ForaDoContrato() throws Exception {
        Set<String> faltandoNoContrato = ContratoOpenApi.operacoesDaApi(mockMvc).stream()
                .filter(operacao -> SPRINT5.matcher(caminhoDe(operacao)).matches())
                .collect(Collectors.toCollection(TreeSet::new));
        faltandoNoContrato.removeAll(CONTRATO.operacoes());

        assertThat(faltandoNoContrato).as("operações da API que o contrato não descreve").isEmpty();
    }

    @Test
    @DisplayName("T174 RQ-01: o contrato não promete endpoint inexistente")
    void contratoNaoPrometeEndpointInexistente() throws Exception {
        Set<String> faltandoNaApi = new TreeSet<>(CONTRATO.operacoes());
        faltandoNaApi.removeAll(ContratoOpenApi.operacoesDaApi(mockMvc));

        assertThat(faltandoNaApi).as("operações do contrato que a API não tem").isEmpty();
    }
}
