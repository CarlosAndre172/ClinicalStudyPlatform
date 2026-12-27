import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { VinculoResponse } from '../../api/tipos'
import { vinculosApi } from '../../api/vinculos'
import { usuariosApi } from '../../services/recursos'
import { erroHttp } from '../../test/ambiente'
import type { Usuario } from '../../types/usuario'
import { carregarEstudosDisponiveis } from './estudosDisponiveis'
import { VinculosDoUsuario } from './VinculosDoUsuario'

vi.mock('../../api/vinculos', () => ({
  vinculosApi: { daConta: vi.fn(), criar: vi.fn(), remover: vi.fn(), doEstudo: vi.fn() },
}))
vi.mock('../../services/recursos', () => ({ usuariosApi: { buscar: vi.fn(), listar: vi.fn() } }))

const daConta = vi.mocked(vinculosApi.daConta)
const criar = vi.mocked(vinculosApi.criar)
const remover = vi.mocked(vinculosApi.remover)
const buscar = vi.mocked(usuariosApi.buscar)
const listar = vi.mocked(usuariosApi.listar)

function conta(id: string, perfil: Usuario['perfil'], nome = `Conta ${id}`): Usuario {
  return { id, nome, email: `${id}@clinicalstudy.test`, perfil, ativo: true } as Usuario
}

function vinculo(id: string, usuarioId: string, estudoId: string, estudoTitulo: string,
  papel: VinculoResponse['papel'] = 'PESQUISADOR'): VinculoResponse {
  return {
    id, usuarioId, usuarioNome: 'Nome', usuarioEmail: null, estudoId, estudoTitulo, papel, criadoPorNome: null,
    criadoEm: '2027-01-04T09:00:00-03:00',
  }
}

const pesquisadora = conta('u-1', 'PESQUISADOR', 'Ana Pesquisadora')
const vinculoA = vinculo('v-1', 'u-1', 'e-a', 'Estudo A')

function renderizar(id = 'u-1') {
  render(
    <MemoryRouter initialEntries={[`/usuarios/${id}/vinculos`]}>
      <Routes>
        <Route path="/usuarios/:id/vinculos" element={<VinculosDoUsuario />} />
      </Routes>
    </MemoryRouter>,
  )
}

describe('VinculosDoUsuario (RF31, T174, RQ-T174-08)', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    buscar.mockResolvedValue(pesquisadora)
    listar.mockResolvedValue([pesquisadora, conta('u-2', 'PESQUISADOR'), conta('u-3', 'COORDENADOR')])
    daConta.mockImplementation(async (usuarioId) =>
      usuarioId === 'u-1' ? [vinculoA] : [vinculo('v-2', 'u-2', 'e-b', 'Estudo B'), vinculo('v-3', 'u-2', 'e-a', 'Estudo A')],
    )
    vi.spyOn(window, 'confirm').mockReturnValue(true)
  })

  afterEach(() => vi.restoreAllMocks())

  it('lista os vínculos da conta com estudo e papel', async () => {
    renderizar()

    const linha = (await screen.findByRole('cell', { name: 'Estudo A' })).closest('tr') as HTMLElement
    expect(within(linha).getByText('Pesquisador')).toBeInTheDocument()
    expect(within(linha).getByRole('button', { name: 'Remover' })).toBeInTheDocument()
    expect(screen.getByText('Ana Pesquisadora')).toBeInTheDocument()
  })

  it('adiciona um vínculo escolhendo o estudo (só os que ainda não tem) e recarrega a lista', async () => {
    criar.mockResolvedValue(vinculo('v-9', 'u-1', 'e-b', 'Estudo B'))
    renderizar()

    const seletor = await screen.findByRole('combobox', { name: 'Estudo' })
    await screen.findByRole('option', { name: 'Estudo B' })
    expect(screen.queryByRole('option', { name: 'Estudo A' })).not.toBeInTheDocument()
    await userEvent.selectOptions(seletor, 'e-b')
    await userEvent.click(screen.getByRole('button', { name: 'Adicionar vínculo' }))

    expect(criar).toHaveBeenCalledWith('u-1', 'e-b')
    await waitFor(() => expect(daConta.mock.calls.filter(([id]) => id === 'u-1').length).toBeGreaterThan(1))
  })

  it('erro da API na adição aparece no campo e como mensagem', async () => {
    criar.mockRejectedValue(erroHttp(409, 'duplicado', 'VINCULO_DUPLICADO'))
    renderizar()

    await screen.findByRole('option', { name: 'Estudo B' })
    await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Estudo' }), 'e-b')
    await userEvent.click(screen.getByRole('button', { name: 'Adicionar vínculo' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Esta conta já é pesquisadora deste estudo.')
    expect(screen.getAllByText('Esta conta já é pesquisadora deste estudo.')).toHaveLength(2)
  })

  it('sem estudo escolhido, avisa no campo e não chama a API', async () => {
    renderizar()

    await screen.findByRole('option', { name: 'Estudo B' })
    await userEvent.click(screen.getByRole('button', { name: 'Adicionar vínculo' }))

    expect(screen.getByText('Escolha o estudo')).toBeInTheDocument()
    expect(criar).not.toHaveBeenCalled()
  })

  it('remove o vínculo após confirmação', async () => {
    remover.mockResolvedValue()
    renderizar()

    await userEvent.click(await screen.findByRole('button', { name: 'Remover' }))

    expect(remover).toHaveBeenCalledWith('v-1')
  })

  it('o último pesquisador do estudo não é removido: a mensagem explica', async () => {
    remover.mockRejectedValue(erroHttp(409, 'último', 'ULTIMO_PESQUISADOR_DO_ESTUDO'))
    renderizar()

    await userEvent.click(await screen.findByRole('button', { name: 'Remover' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Este é o único pesquisador do estudo.')
  })

  it('conta participante: só consulta, sem adicionar nem remover o vínculo de participante', async () => {
    buscar.mockResolvedValue(conta('u-5', 'PARTICIPANTE', 'Pessoa Participante'))
    daConta.mockResolvedValue([vinculo('v-5', 'u-5', 'e-a', 'Estudo A', 'PARTICIPANTE')])
    renderizar('u-5')

    expect(await screen.findByRole('cell', { name: 'Participante' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Remover' })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Adicionar vínculo' })).not.toBeInTheDocument()
    expect(screen.getByText(/feito pela coordenação/)).toBeInTheDocument()
  })
})

describe('carregarEstudosDisponiveis', () => {
  it('junta os estudos dos vínculos das contas pesquisadoras, sem repetir, por título', async () => {
    listar.mockResolvedValue([conta('u-1', 'PESQUISADOR'), conta('u-2', 'PESQUISADOR'), conta('u-3', 'ADMINISTRADOR')])
    daConta.mockImplementation(async (id) =>
      id === 'u-1' ? [vinculo('v-1', 'u-1', 'e-b', 'Estudo B')] : [vinculo('v-2', 'u-2', 'e-a', 'Estudo A'),
        vinculo('v-3', 'u-2', 'e-b', 'Estudo B')],
    )

    await expect(carregarEstudosDisponiveis()).resolves.toEqual([
      { id: 'e-a', titulo: 'Estudo A' },
      { id: 'e-b', titulo: 'Estudo B' },
    ])
    expect(daConta).not.toHaveBeenCalledWith('u-3')
  })
})
