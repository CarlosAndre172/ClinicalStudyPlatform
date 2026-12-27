import { beforeEach, describe, expect, it, vi } from 'vitest'
import { api } from '../services/api'
import { vinculosApi } from './vinculos'

vi.mock('../services/api', () => ({ api: { get: vi.fn(), post: vi.fn(), delete: vi.fn() } }))

const get = vi.mocked(api.get)
const post = vi.mocked(api.post)
const remover = vi.mocked(api.delete)

describe('vinculosApi (RF31, T174)', () => {
  beforeEach(() => vi.clearAllMocks())

  it('daConta e doEstudo leem as listas', async () => {
    get.mockResolvedValue({ data: [] })

    await vinculosApi.daConta('u-1')
    await vinculosApi.doEstudo('e-1')

    expect(get).toHaveBeenNthCalledWith(1, '/api/usuarios/u-1/vinculos')
    expect(get).toHaveBeenNthCalledWith(2, '/api/estudos/e-1/vinculos')
  })

  it('criar envia sempre o papel PESQUISADOR', async () => {
    post.mockResolvedValue({ data: { id: 'v-1' } })

    await expect(vinculosApi.criar('u-1', 'e-1')).resolves.toEqual({ id: 'v-1' })
    expect(post).toHaveBeenCalledWith('/api/usuarios/u-1/vinculos', { estudoId: 'e-1', papel: 'PESQUISADOR' })
  })

  it('remover chama o DELETE do vínculo', async () => {
    remover.mockResolvedValue({ data: '' })

    await vinculosApi.remover('v-1')
    expect(remover).toHaveBeenCalledWith('/api/vinculos/v-1')
  })
})
