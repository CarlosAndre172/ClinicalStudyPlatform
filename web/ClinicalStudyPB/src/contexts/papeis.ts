import { perfisDaAba } from '../pages/estudos/detalhe/abas'
import type { PerfilUsuario, UsuarioSessao } from '../types/usuario'

// RF31 (T175, RQ-T175-04): papel da conta no estudo aberto. COORDENADOR é global e vale em todos os estudos; o
// ADMINISTRADOR não abre estudos; para as demais contas o papel vem do vínculo daquele estudo.
export type PapelNoEstudo = 'COORDENADOR' | 'PESQUISADOR' | 'PARTICIPANTE'

export function papelNoEstudo(usuario: UsuarioSessao, estudoId: string): PapelNoEstudo | null {
  if (usuario.perfil === 'COORDENADOR') return 'COORDENADOR'
  if (usuario.perfil === 'ADMINISTRADOR') return null
  return usuario.vinculos?.find((vinculo) => vinculo.estudoId === estudoId)?.papel ?? null
}

/**
 * Papel com que a web mostra um estudo que a API já devolveu. A sessão é lida no login: se o administrador criou o
 * vínculo depois, a API (que decide, T173) já libera o estudo e a conta pesquisadora o vê como pesquisadora.
 */
export function papelNoEstudoCarregado(usuario: UsuarioSessao, estudoId: string): PapelNoEstudo | null {
  const papel = papelNoEstudo(usuario, estudoId)
  if (papel === null && usuario.perfil === 'PESQUISADOR') return 'PESQUISADOR'
  return papel
}

/** A aba do estudo é do papel? O participante nunca abre estudos na web (usa o aplicativo, RQ-T175-07). */
export function podeNoEstudo(usuario: UsuarioSessao, estudoId: string, aba: string): boolean {
  return podePapelNaAba(papelNoEstudo(usuario, estudoId), aba)
}

export function podePapelNaAba(papel: PapelNoEstudo | null, aba: string): boolean {
  if (papel === null || papel === 'PARTICIPANTE') return false
  return perfisDaAba(aba).includes(papel as PerfilUsuario)
}

/** Estudos em que a conta participa (pelo aplicativo), para a nota da web. */
export function estudosComoParticipante(usuario: UsuarioSessao) {
  return (usuario.vinculos ?? []).filter((vinculo) => vinculo.papel === 'PARTICIPANTE')
}
