package UEPB.ESWII.ClinicalStudyPB.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.LoginRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.LoginResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.MinhaSessaoResponse;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoDaSessao;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PerfilUsuario;
import UEPB.ESWII.ClinicalStudyPB.domain.model.Usuario;
import UEPB.ESWII.ClinicalStudyPB.repository.UsuarioRepository;
import UEPB.ESWII.ClinicalStudyPB.repository.VinculoEstudoRepository;
import UEPB.ESWII.ClinicalStudyPB.security.TokenService;

/**
 * Serviço de autenticação e validação de credenciais (T20 — Task 3063).
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final VinculoEstudoRepository vinculoRepository;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            VinculoEstudoRepository vinculoRepository) {
        this.vinculoRepository = vinculoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /**
     * Valida as credenciais informadas e emite o token de acesso.
     *
     * <p>E-mail inexistente, senha incorreta ou usuário inativo resultam na mesma
     * exceção genérica para impedir enumeração de usuários.</p>
     */
    public LoginResponse autenticar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(UsuarioService.normalizarEmail(request.email()))
                .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

        if (!usuario.isAtivo() || !passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        String token = tokenService.gerarToken(usuario);
        return new LoginResponse(token, usuario.getPerfil(), vinculosDe(usuario));
    }

    /** {@code GET /api/auth/me} (T175): a conta do token e os vínculos dela. */
    public MinhaSessaoResponse sessao(UUID id) {
        Usuario usuario = buscarUsuarioAutenticado(id);
        return MinhaSessaoResponse.de(usuario, vinculosDe(usuario));
    }

    /**
     * Vínculos por estudo, por título (RQ-T175-02). Administrador e coordenador têm papel global e sempre recebem lista
     * vazia, mesmo que haja linha antiga na tabela.
     */
    List<VinculoDaSessao> vinculosDe(Usuario usuario) {
        if (usuario.getPerfil() == PerfilUsuario.ADMINISTRADOR || usuario.getPerfil() == PerfilUsuario.COORDENADOR) {
            return List.of();
        }
        return vinculoRepository.vinculosDaSessao(usuario.getId());
    }

    /** Busca o usuário identificado pela claim {@code sub} do token. */
    public Usuario buscarUsuarioAutenticado(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
    }
}
