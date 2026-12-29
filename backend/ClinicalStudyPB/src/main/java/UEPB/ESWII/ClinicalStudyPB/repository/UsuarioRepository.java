package UEPB.ESWII.ClinicalStudyPB.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.ContaParticipanteResponse;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Usuario;
import jakarta.persistence.LockModeType;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    /** RF23 (T180): serializa gravações de horário da mesma conta, inclusive entre estudos. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarComBloqueio(@Param("id") UUID id);

    boolean existsByEmail(String email);
    Optional<Usuario> findByEmail(String email);
    long countByPerfilAndAtivoTrue(PerfilUsuario perfil);

    /** RF31 (T176, RQ-T176-05): a conta do token ainda existe e está ativa. */
    boolean existsByIdAndAtivoTrue(UUID id);

    /** Contas de participante ativas que ainda não pertencem a nenhum candidato, por nome (T111, RQ-T111-07). */
    @Query("select new UEPB.ESWII.ClinicalStudyPB.controller.dto.ContaParticipanteResponse(u.id, u.nome, u.email) "
            + "from Usuario u where u.perfil = UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario.PARTICIPANTE "
            + "and u.ativo = true and not exists (select 1 from Candidato c where c.usuario = u) "
            + "order by u.nome, u.email")
    List<ContaParticipanteResponse> listarContasDisponiveis();

    /**
     * Contas que podem ser ligadas a um participante do estudo (RF31, T174, RQ-T174-05): perfil PARTICIPANTE ou
     * PESQUISADOR, ativas, sem vínculo nem candidato naquele estudo; por nome.
     */
    @Query("select new UEPB.ESWII.ClinicalStudyPB.controller.dto.ContaParticipanteResponse(u.id, u.nome, u.email) "
            + "from Usuario u where u.perfil in (UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario.PARTICIPANTE, "
            + "UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario.PESQUISADOR) and u.ativo = true "
            + "and not exists (select 1 from Candidato c where c.usuario = u and c.estudo.id = :estudoId) "
            + "and not exists (select 1 from VinculoEstudo v where v.usuario = u and v.estudo.id = :estudoId) "
            + "order by u.nome, u.email")
    List<ContaParticipanteResponse> listarContasDisponiveisNoEstudo(@Param("estudoId") UUID estudoId);
}
