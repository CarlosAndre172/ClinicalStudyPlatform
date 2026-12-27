package UEPB.ESWII.ClinicalStudyPB.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VinculoEstudo;

/** Vínculos conta + estudo + papel (RF31, T171). */
public interface VinculoEstudoRepository extends JpaRepository<VinculoEstudo, UUID> {

    boolean existsByUsuarioIdAndEstudoId(UUID usuarioId, UUID estudoId);

    /** Vínculos da conta, com o estudo carregado na mesma consulta (sessão do login e tela de usuários). */
    @Query("select v from VinculoEstudo v join fetch v.estudo where v.usuario.id = :usuarioId order by v.estudo.titulo")
    List<VinculoEstudo> findByUsuarioId(@Param("usuarioId") UUID usuarioId);

    /** Vínculos do estudo, com a conta e o autor carregados na mesma consulta (ficha do estudo). */
    @Query("select v from VinculoEstudo v join fetch v.usuario left join fetch v.criadoPor "
            + "where v.estudo.id = :estudoId order by v.papel, v.usuario.nome")
    List<VinculoEstudo> findByEstudoId(@Param("estudoId") UUID estudoId);

    long countByEstudoIdAndPapel(UUID estudoId, PapelVinculo papel);
}
