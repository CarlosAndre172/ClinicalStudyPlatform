import { vinculosApi } from '../../api/vinculos'
import { usuariosApi } from '../../services/recursos'

export type EstudoDisponivel = { id: string; titulo: string }

/**
 * Estudos que o administrador pode escolher. Ele não lê estudos (ajuste 7 das convenções da Sprint 5), então a lista
 * vem dos vínculos das contas pesquisadoras: todo estudo tem ao menos um pesquisador (ULTIMO_PESQUISADOR_DO_ESTUDO e
 * o vínculo do responsável na criação), e o vínculo só traz id e título.
 */
export async function carregarEstudosDisponiveis(): Promise<EstudoDisponivel[]> {
  const pesquisadoras = (await usuariosApi.listar()).filter((usuario) => usuario.perfil === 'PESQUISADOR')
  const listas = await Promise.all(pesquisadoras.map((usuario) => vinculosApi.daConta(usuario.id)))
  const porId = new Map<string, EstudoDisponivel>()
  for (const vinculo of listas.flat()) {
    porId.set(vinculo.estudoId, { id: vinculo.estudoId, titulo: vinculo.estudoTitulo })
  }
  return [...porId.values()].sort((a, b) => a.titulo.localeCompare(b.titulo, 'pt-BR'))
}
