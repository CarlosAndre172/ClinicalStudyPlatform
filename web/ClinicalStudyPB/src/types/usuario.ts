// Espelha o enum PerfilUsuario do backend
export type PerfilUsuario = 'ADMINISTRADOR' | 'PESQUISADOR' | 'COORDENADOR' | 'PARTICIPANTE'

export const perfis: PerfilUsuario[] = ['ADMINISTRADOR', 'PESQUISADOR', 'COORDENADOR', 'PARTICIPANTE']

export const rotulosPerfil: Record<PerfilUsuario, string> = {
  ADMINISTRADOR: 'Administrador',
  PESQUISADOR: 'Pesquisador',
  COORDENADOR: 'Coordenador',
  PARTICIPANTE: 'Participante',
}

// Perfis atendidos pela aplicação web; o participante usa o app mobile
export const perfisWeb: PerfilUsuario[] = ['ADMINISTRADOR', 'PESQUISADOR', 'COORDENADOR']

// RF31 (T175): papel da conta em um estudo, devolvido no login e em /api/auth/me (VinculoDaSessao)
export type PapelVinculo = 'PESQUISADOR' | 'PARTICIPANTE'

export type VinculoDaSessao = {
  estudoId: string
  estudoTitulo: string
  papel: PapelVinculo
}

export type UsuarioSessao = {
  id: string
  nome: string
  email: string
  perfil: PerfilUsuario
  // Ausente nas respostas antigas e nos testes que não tratam de papéis: vale como lista vazia
  vinculos?: VinculoDaSessao[]
}

// UsuarioResponse da API
export type Usuario = UsuarioSessao & {
  ativo: boolean
}

export type UsuarioCriacao = {
  nome: string
  email: string
  senha: string
  perfil: PerfilUsuario
}

export type UsuarioAtualizacao = {
  nome: string
  email: string
  senha?: string
  perfil: PerfilUsuario
  ativo: boolean
}
