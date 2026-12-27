package UEPB.ESWII.ClinicalStudyPB.domain.enums;

/**
 * Papel efetivo de uma conta em um estudo (RF31, T172), calculado a cada requisição por
 * {@code AutorizacaoPorEstudo.papelDe}: ADMINISTRADOR e COORDENADOR vêm do perfil global; PESQUISADOR e PARTICIPANTE
 * vêm do vínculo em {@code vinculos_estudo}; NENHUM quando a conta não tem relação com o estudo.
 */
public enum PapelNoEstudo {
    ADMINISTRADOR,
    COORDENADOR,
    PESQUISADOR,
    PARTICIPANTE,
    NENHUM
}
