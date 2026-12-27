package UEPB.ESWII.ClinicalStudyPB.support;

import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Coloca uma conta no {@code SecurityContext} como o filtro do JWT faria (nome = id da conta, authority
 * {@code ROLE_<perfil>}), para testes que chamam serviços filtrados por vínculo direto, sem MockMvc (RF31, T173).
 */
public final class ContaNoContexto {

    /** Coordenador do seed V2: lê todos os estudos. */
    public static final UUID COORDENADOR = UUID.fromString("33333333-3333-4333-8333-333333333333");

    private ContaNoContexto() {
    }

    public static void entrarComo(UUID conta, String perfil) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(conta.toString(),
                null, List.of(new SimpleGrantedAuthority("ROLE_" + perfil))));
    }

    public static void coordenador() {
        entrarComo(COORDENADOR, "COORDENADOR");
    }

    public static void sair() {
        SecurityContextHolder.clearContext();
    }
}
