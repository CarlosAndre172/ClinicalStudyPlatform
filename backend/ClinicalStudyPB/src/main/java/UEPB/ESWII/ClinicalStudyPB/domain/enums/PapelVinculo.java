package UEPB.ESWII.ClinicalStudyPB.domain.enums;

/**
 * Papel de uma conta em um estudo (RF31, T171). Separado de {@link PerfilUsuario}: o perfil continua global na conta
 * (ADMINISTRADOR e COORDENADOR valem em todos os estudos), e PESQUISADOR e PARTICIPANTE passam a valer por estudo.
 */
public enum PapelVinculo {
    PESQUISADOR,
    PARTICIPANTE
}
