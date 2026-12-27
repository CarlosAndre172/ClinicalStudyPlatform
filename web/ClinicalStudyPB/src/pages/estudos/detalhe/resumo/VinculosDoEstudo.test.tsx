import { screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { VinculoResponse } from '../../../../api/tipos'
import { vinculosApi } from '../../../../api/vinculos'
import { erroHttp, estudoBase, renderizarAba } from '../../../../test/ambiente'
import type { PerfilUsuario } from '../../../../types/usuario'
import { VinculosDoEstudo } from './VinculosDoEstudo'

vi.mock('../../../../api/vinculos', () => ({ vinculosApi: { doEstudo: vi.fn() } }))

const doEstudo = vi.mocked(vinculosApi.doEstudo)

const vinculos: VinculoResponse[] = [
  {
    id: 'v-1', usuarioId: 'u-1', usuarioNome: 'Pesquisador Demo', usuarioEmail: 'demo.pesquisador@clinicalstudy.test',
    estudoId: estudoBase.id, estudoTitulo: estudoBase.titulo, papel: 'PESQUISADOR', criadoPorNome: null,
    criadoEm: '2027-01-04T09:00:00-03:00',
  },
  {
    id: 'v-2', usuarioId: 'u-2', usuarioNome: 'Pessoa Ípsilon (Ficticia)', usuarioEmail: null,
    estudoId: estudoBase.id, estudoTitulo: estudoBase.titulo, papel: 'PARTICIPANTE', criadoPorNome: 'Coordenação',
    criadoEm: '2027-01-04T09:00:00-03:00',
  },
]

function renderizar(perfil: PerfilUsuario) {
  renderizarAba(<VinculosDoEstudo estudoId={estudoBase.id} />, { perfil })
}

describe('VinculosDoEstudo (RF31, T174, RQ-T174-09)', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    doEstudo.mockResolvedValue(vinculos)
  })

  it.each<PerfilUsuario>(['COORDENADOR', 'PESQUISADOR'])('%s vê os nomes e papéis, sem e-mail e sem botões', async (perfil) => {
    renderizar(perfil)

    expect(await screen.findByText('Pesquisador Demo · Pesquisador')).toBeInTheDocument()
    expect(screen.getByText('Pessoa Ípsilon (Ficticia) · Participante')).toBeInTheDocument()
    expect(screen.queryByText(/@clinicalstudy\.test/)).not.toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
    expect(doEstudo).toHaveBeenCalledWith(estudoBase.id)
  })

  it('lista vazia tem texto próprio', async () => {
    doEstudo.mockResolvedValue([])
    renderizar('COORDENADOR')

    expect(await screen.findByText('Nenhuma conta vinculada a este estudo.')).toBeInTheDocument()
  })

  it('erro da API aparece como alerta', async () => {
    doEstudo.mockRejectedValue(erroHttp(500, 'Falha no servidor'))
    renderizar('PESQUISADOR')

    expect(await screen.findByRole('alert')).toHaveTextContent('Falha no servidor')
  })
})
