import type { ReactNode } from 'react'
import { Navigate, Outlet, useLocation, useOutletContext } from 'react-router'
import { podePapelNaAba, type PapelNoEstudo } from '../contexts/papeis'
import { useSessao } from '../contexts/sessao'
import { AcessoNegadoPage } from '../pages/AcessoNegadoPage'
import type { EstudoDetalheContexto } from '../pages/estudos/detalhe/contexto'
import type { PerfilUsuario } from '../types/usuario'

// Guards de rota (T25). A autorização real é feita pela API (T24);
// aqui só se evita mostrar telas que o perfil não pode usar.

export function RequerAutenticacao({ children }: { children?: ReactNode }) {
  const { usuario, carregando } = useSessao()
  const local = useLocation()

  if (carregando) {
    return <p className="carregando">Carregando sessão…</p>
  }
  if (!usuario) {
    return <Navigate to="/login" replace state={{ de: local.pathname }} />
  }
  return children ?? <Outlet />
}

export function RequerPerfil({ perfis, children }: { perfis: PerfilUsuario[]; children?: ReactNode }) {
  const { usuario } = useSessao()
  if (!usuario || !perfis.includes(usuario.perfil)) {
    return <AcessoNegadoPage />
  }
  return children ?? <Outlet />
}

/**
 * RF31 (T175, RQ-T175-06): guard das abas do estudo pelo papel no estudo aberto (repassado pelo EstudoDetalhePage).
 * Sem papel de leitura, "Acesso negado"; nunca a aba.
 */
export function RequerPapelNaAba({ aba, children }: { aba: string; children?: ReactNode }) {
  const { usuario } = useSessao()
  const contexto = useOutletContext<EstudoDetalheContexto | undefined>()
  if (!usuario) return <AcessoNegadoPage />
  // Fora do detalhe do estudo (testes de rota antigos) o contexto não traz o papel: vale o perfil global
  const papel = contexto?.papel !== undefined ? contexto.papel : papelDoPerfil(usuario.perfil)
  if (!podePapelNaAba(papel, aba)) {
    return <AcessoNegadoPage mensagem="Seu papel neste estudo não dá acesso a esta seção." />
  }
  return children ?? <Outlet />
}

function papelDoPerfil(perfil: PerfilUsuario): PapelNoEstudo | null {
  return perfil === 'COORDENADOR' || perfil === 'PESQUISADOR' ? perfil : null
}
