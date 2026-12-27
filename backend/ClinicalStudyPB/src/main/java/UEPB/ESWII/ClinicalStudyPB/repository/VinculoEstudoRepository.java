package UEPB.ESWII.ClinicalStudyPB.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.domain.model.VinculoEstudo;

/** Vínculos conta + estudo + papel (RF31, T171). */
public interface VinculoEstudoRepository extends JpaRepository<VinculoEstudo, UUID> {

    /** Ordem por papel das listagens (T174, RQ-T174-07): PESQUISADOR antes de PARTICIPANTE. */
    String PESQUISADOR_PRIMEIRO =
            "case when v.papel = UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo.PESQUISADOR then 0 else 1 end";

    boolean existsByUsuarioIdAndEstudoId(UUID usuarioId, UUID estudoId);

    /** Vínculos da conta, com o estudo carregado na mesma consulta (sessão do login e tela de usuários). */
    @Query("select v from VinculoEstudo v join fetch v.estudo join fetch v.usuario left join fetch v.criadoPor "
            + "where v.usuario.id = :usuarioId order by " + PESQUISADOR_PRIMEIRO + ", v.estudo.titulo")
    List<VinculoEstudo> findByUsuarioId(@Param("usuarioId") UUID usuarioId);

    /** Vínculos do estudo, com a conta, o estudo e o autor carregados na mesma consulta (ficha do estudo). */
    @Query("select v from VinculoEstudo v join fetch v.usuario join fetch v.estudo left join fetch v.criadoPor "
            + "where v.estudo.id = :estudoId order by " + PESQUISADOR_PRIMEIRO + ", v.usuario.nome")
    List<VinculoEstudo> findByEstudoId(@Param("estudoId") UUID estudoId);

    long countByEstudoIdAndPapel(UUID estudoId, PapelVinculo papel);

    /** Papel da conta no estudo, sem carregar a entidade (T172: uma consulta por verificação). */
    @Query("select v.papel from VinculoEstudo v where v.usuario.id = :usuarioId and v.estudo.id = :estudoId")
    Optional<PapelVinculo> papelDe(@Param("usuarioId") UUID usuarioId, @Param("estudoId") UUID estudoId);

    /** Ids dos estudos em que a conta tem o papel (filtro das listagens, T172/T173). */
    @Query("select v.estudo.id from VinculoEstudo v where v.usuario.id = :usuarioId and v.papel = :papel")
    Set<UUID> estudosComPapel(@Param("usuarioId") UUID usuarioId, @Param("papel") PapelVinculo papel);

    boolean existsByUsuarioIdAndPapel(UUID usuarioId, PapelVinculo papel);

    boolean existsByUsuarioId(UUID usuarioId);

    boolean existsByCriadoPorId(UUID usuarioId);

    /** Estudo do vínculo, sem carregar a entidade (para bloquear o estudo antes de ler o vínculo, T174). */
    @Query("select v.estudo.id from VinculoEstudo v where v.id = :id")
    Optional<UUID> estudoDoVinculo(@Param("id") UUID id);

    @Query("select v from VinculoEstudo v join fetch v.usuario join fetch v.estudo left join fetch v.criadoPor "
            + "where v.id = :id")
    Optional<VinculoEstudo> buscarCompleto(@Param("id") UUID id);

    /**
     * Vínculos da sessão (login e /api/auth/me, T175) por projeção, sem carregar entidades: o login não deixa estudos
     * no contexto de persistência de quem o chama.
     */
    @Query("select new UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoDaSessao(v.estudo.id, v.estudo.titulo, v.papel) "
            + "from VinculoEstudo v where v.usuario.id = :usuarioId order by v.estudo.titulo, v.estudo.id")
    List<UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoDaSessao> vinculosDaSessao(@Param("usuarioId") UUID usuarioId);
}
