package UEPB.ESWII.ClinicalStudyPB.controller.dto;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Erro", description = "Formato único de erro da API")
public record ErroResponse(
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED) Integer status,
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED) String codigoRegra,
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED) String mensagem,
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED) List<ErroCampoResponse> errosCampo,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String erro,
        @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED) String codigo,
        @Schema(description = "Objeto opcional com informações complementares da regra; omitido quando vazio. "
                + "Para CONFLITO_DE_HORARIO, contém visitaAgendadaId, visitaNome, estudoTitulo, dataHora "
                + "e dataHoraTermino somente quando o autor pode ler o estudo da visita conflitante.",
                type = "object", additionalProperties = Schema.AdditionalPropertiesValue.TRUE,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED) Map<String, Object> detalhes) {

    public static final String DESCRICAO_CONFLITO_HORARIO = "Regra de negócio violada, incluindo "
            + "CONFLITO_DE_HORARIO (RF23). Se o autor não pode ler o estudo conflitante, mantém o 409 "
            + "com mensagem genérica e sem detalhes.";

    public static final String EXEMPLO_CONFLITO_HORARIO = """
            {
              "status": 409,
              "codigoRegra": "CONFLITO_DE_HORARIO",
              "mensagem": "Conflito de horário com «Retorno 30 dias» (Estudo fictício), de 19/11/2026 09:30 a 19/11/2026 10:30.",
              "errosCampo": [],
              "erro": "Conflito de horário com «Retorno 30 dias» (Estudo fictício), de 19/11/2026 09:30 a 19/11/2026 10:30.",
              "codigo": "CONFLITO_DE_HORARIO",
              "detalhes": {
                "visitaAgendadaId": "d6300000-0000-4000-8000-000000001982",
                "visitaNome": "Retorno 30 dias",
                "estudoTitulo": "Estudo fictício",
                "dataHora": "2026-11-19T09:30:00-03:00",
                "dataHoraTermino": "2026-11-19T10:30:00-03:00"
              }
            }
            """;


    @Schema(name = "ErroCampo")
    public record ErroCampoResponse(String campo, String erro) {
    }
}
