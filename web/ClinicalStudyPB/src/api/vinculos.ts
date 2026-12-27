import { api } from '../services/api'
import type { VinculoResponse } from './tipos'

// RF31 (T174): vínculos por estudo. O administrador gere os de pesquisador na tela de Usuários; coordenador e
// pesquisador do estudo consultam os vínculos do estudo na aba Resumo. O vínculo de participante nasce da conta do
// participante (coordenador) e não é criado nem removido por aqui.
export const vinculosApi = {
  daConta: async (usuarioId: string) =>
    (await api.get<VinculoResponse[]>(`/api/usuarios/${usuarioId}/vinculos`)).data,
  criar: async (usuarioId: string, estudoId: string) =>
    (await api.post<VinculoResponse>(`/api/usuarios/${usuarioId}/vinculos`, { estudoId, papel: 'PESQUISADOR' })).data,
  remover: async (vinculoId: string) => {
    await api.delete(`/api/vinculos/${vinculoId}`)
  },
  doEstudo: async (estudoId: string) => (await api.get<VinculoResponse[]>(`/api/estudos/${estudoId}/vinculos`)).data,
}
