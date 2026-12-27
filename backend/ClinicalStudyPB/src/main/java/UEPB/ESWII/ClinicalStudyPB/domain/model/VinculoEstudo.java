package UEPB.ESWII.ClinicalStudyPB.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Vínculo de uma conta com um estudo, com o papel que ela tem nele (RF31, T171). Uma conta tem no máximo um vínculo
 * por estudo ({@code uk_vinculos_estudo_usuario_estudo}), então não pode ser pesquisadora e participante do mesmo
 * estudo. As permissões por estudo (T172) são decididas a partir destes vínculos.
 */
@Entity
@Table(name = "vinculos_estudo",
        uniqueConstraints = @UniqueConstraint(name = "uk_vinculos_estudo_usuario_estudo",
                columnNames = { "usuario_id", "estudo_id" }))
@Getter
@Setter
@NoArgsConstructor
public class VinculoEstudo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudo_id", nullable = false)
    private Estudo estudo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PapelVinculo papel;

    /** Quem criou o vínculo; nulo quando veio da migration (T171) ou foi criado automaticamente pelo sistema. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_id")
    private Usuario criadoPor;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    public VinculoEstudo(Usuario usuario, Estudo estudo, PapelVinculo papel, Usuario criadoPor) {
        this.usuario = usuario;
        this.estudo = estudo;
        this.papel = papel;
        this.criadoPor = criadoPor;
        this.criadoEm = LocalDateTime.now();
    }
}
