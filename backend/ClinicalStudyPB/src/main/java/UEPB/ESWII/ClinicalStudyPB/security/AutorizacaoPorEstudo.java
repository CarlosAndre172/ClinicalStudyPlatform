package UEPB.ESWII.ClinicalStudyPB.security;

import java.util.Set;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelNoEstudo;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.repository.VinculoEstudoRepository;
import UEPB.ESWII.ClinicalStudyPB.service.RecursoNaoEncontradoException;
import jakarta.persistence.EntityManager;

/**
 * Camada 2 da autorização (RF31, T172; seção 3 e ajuste 5 das convenções da Sprint 5): o papel da conta <b>no
 * estudo</b>. A camada 1 continua no {@code @PreAuthorize} com {@link Permissoes} (perfil global, 403) e roda antes;
 * este componente é chamado na primeira linha do método do controller (T173), antes de ler qualquer dado.
 *
 * <ul>
 *   <li>Sem papel de leitura no estudo: {@link RecursoNaoEncontradoException} (404) com a mesma mensagem de estudo
 *       inexistente, para não revelar que o estudo existe.</li>
 *   <li>Com leitura e sem permissão para a operação: {@link AcessoNegadoException} (403 {@code ACESSO_NEGADO}).</li>
 * </ul>
 *
 * <p>O vínculo é consultado no banco a cada chamada, sem cache e sem claim nova no token: um vínculo removido deixa de
 * valer na requisição seguinte, com o mesmo token. A regra não fica em SpEL porque o {@code @PreAuthorize} embrulha as
 * exceções em {@code IllegalArgumentException} e o 404 não sairia com a mensagem certa.</p>
 */
@Component("autorizacaoPorEstudo")
@Transactional(readOnly = true)
public class AutorizacaoPorEstudo {

    private final VinculoEstudoRepository vinculos;
    private final EntityManager em;

    public AutorizacaoPorEstudo(VinculoEstudoRepository vinculos, EntityManager em) {
        this.vinculos = vinculos;
        this.em = em;
    }

    /** Papel da conta autenticada no estudo (RQ-T172-01). */
    public PapelNoEstudo papelDe(UUID estudoId) {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (temPerfil(autenticacao, "ADMINISTRADOR")) {
            return PapelNoEstudo.ADMINISTRADOR;
        }
        if (temPerfil(autenticacao, "COORDENADOR")) {
            return PapelNoEstudo.COORDENADOR;
        }
        UUID usuarioId = usuarioId(autenticacao);
        if (usuarioId == null || estudoId == null) {
            return PapelNoEstudo.NENHUM;
        }
        return vinculos.papelDe(usuarioId, estudoId)
                .map(papel -> papel == PapelVinculo.PESQUISADOR ? PapelNoEstudo.PESQUISADOR : PapelNoEstudo.PARTICIPANTE)
                .orElse(PapelNoEstudo.NENHUM);
    }

    /**
     * Aplica a matriz papel × operação ao estudo (RQ-T172-02): 404 sem leitura, 403 com leitura e sem a operação.
     */
    public void exigir(UUID estudoId, Operacao operacao) {
        PapelNoEstudo papel = papelDe(estudoId);
        if (papel == PapelNoEstudo.ADMINISTRADOR) {
            // a camada 1 já recusa o administrador nos endpoints de estudo; aqui a resposta é a mesma (403)
            throw acessoNegado();
        }
        if (!podeLer(papel)) {
            throw estudoNaoEncontrado(estudoId);
        }
        if (!permite(papel, operacao)) {
            throw acessoNegado();
        }
    }

    /** Se o papel permite a operação (a matriz de {@code docs/sprint5/matriz-de-permissoes.md}). */
    public static boolean permite(PapelNoEstudo papel, Operacao operacao) {
        return switch (papel) {
            case COORDENADOR -> operacao == Operacao.LER || operacao == Operacao.ESCREVER_RECRUTAMENTO;
            case PESQUISADOR -> operacao != Operacao.ESCREVER_RECRUTAMENTO;
            case ADMINISTRADOR, PARTICIPANTE, NENHUM -> false;
        };
    }

    private static boolean podeLer(PapelNoEstudo papel) {
        return papel == PapelNoEstudo.COORDENADOR || papel == PapelNoEstudo.PESQUISADOR;
    }

    /**
     * Ids dos estudos que a conta lê, para filtrar listagens (RQ-T172-05): {@code null} para o coordenador, que lê
     * todos; os estudos com vínculo PESQUISADOR para as demais contas (vazio para administrador e participante).
     */
    public Set<UUID> estudosLegiveis() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (temPerfil(autenticacao, "COORDENADOR")) {
            return null;
        }
        UUID usuarioId = usuarioId(autenticacao);
        if (usuarioId == null || temPerfil(autenticacao, "ADMINISTRADOR")) {
            return Set.of();
        }
        return vinculos.estudosComPapel(usuarioId, PapelVinculo.PESQUISADOR);
    }

    /** Se a conta tem ao menos um vínculo PARTICIPANTE (RQ-T172-06, usado por {@link Permissoes#PARTICIPANTE}). */
    public boolean temVinculoDeParticipante() {
        UUID usuarioId = usuarioId(SecurityContextHolder.getContext().getAuthentication());
        return usuarioId != null && vinculos.existsByUsuarioIdAndPapel(usuarioId, PapelVinculo.PARTICIPANTE);
    }

    /** Id da conta autenticada ({@code sub} do token), ou {@code null} fora de uma requisição autenticada. */
    public UUID contaAtual() {
        return usuarioId(SecurityContextHolder.getContext().getAuthentication());
    }

    // Estudo de cada filho (RQ-T172-04): uma consulta de projeção cada; filho inexistente dá 404.

    public UUID estudoDaParticipacao(UUID participacaoId) {
        return estudoDe("select p.estudo.id from Participacao p where p.id = :id", participacaoId,
                "Participação não encontrada: ");
    }

    public UUID estudoDoCandidato(UUID candidatoId) {
        return estudoDe("select c.estudo.id from Candidato c where c.id = :id", candidatoId,
                "Candidato não encontrado: ");
    }

    public UUID estudoDaVisitaAgendada(UUID visitaAgendadaId) {
        return estudoDe("select va.participacao.estudo.id from VisitaAgendada va where va.id = :id", visitaAgendadaId,
                "Visita agendada não encontrada: ");
    }

    public UUID estudoDaSolicitacao(UUID solicitacaoId) {
        return estudoDe("select s.participacao.estudo.id from SolicitacaoParticipante s where s.id = :id",
                solicitacaoId, "Solicitação não encontrada: ");
    }

    public UUID estudoDaVisitaPrevista(UUID visitaId) {
        return estudoDe("select v.estudo.id from VisitaPlanejada v where v.id = :id", visitaId,
                "Visita não encontrada: ");
    }

    public UUID estudoDaAtividade(UUID acaoId) {
        return estudoDe("select a.visita.estudo.id from Acao a where a.id = :id", acaoId,
                "Atividade não encontrada: ");
    }

    public UUID estudoDoCriterio(UUID criterioId) {
        return estudoDe("select c.estudo.id from Criterio c where c.id = :id", criterioId,
                "Critério não encontrado: ");
    }

    private UUID estudoDe(String jpql, UUID id, String mensagem) {
        if (id == null) {
            throw new RecursoNaoEncontradoException(mensagem + id);
        }
        return em.createQuery(jpql, UUID.class).setParameter("id", id).getResultStream().findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException(mensagem + id));
    }

    private static RecursoNaoEncontradoException estudoNaoEncontrado(UUID estudoId) {
        return new RecursoNaoEncontradoException("Estudo não encontrado: " + estudoId);
    }

    private static AcessoNegadoException acessoNegado() {
        return new AcessoNegadoException("Acesso negado para o seu papel neste estudo");
    }

    private static boolean temPerfil(Authentication autenticacao, String perfil) {
        if (autenticacao == null) {
            return false;
        }
        String authority = "ROLE_" + perfil;
        for (GrantedAuthority concedida : autenticacao.getAuthorities()) {
            if (authority.equals(concedida.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private static UUID usuarioId(Authentication autenticacao) {
        if (autenticacao == null || autenticacao.getName() == null) {
            return null;
        }
        try {
            return UUID.fromString(autenticacao.getName());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
