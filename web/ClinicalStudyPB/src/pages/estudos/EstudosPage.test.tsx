import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { SessaoContext } from '../../contexts/sessao'
import { estudosApi } from '../../services/recursos'
import { sessaoDe } from '../../test/ambiente'
import { EstudosPage } from './EstudosPage'

vi.mock('../../services/recursos', () => ({ estudosApi: { listar: vi.fn(), excluir: vi.fn() } }))

describe('EstudosPage — nota do participante (RF31, T175, RQ-T175-07)', () => {
  beforeEach(() => vi.mocked(estudosApi.listar).mockResolvedValue([]))

  it('a conta de dois papéis vê a nota de que participa do estudo B pelo aplicativo', async () => {
    const sessao = sessaoDe('PESQUISADOR')
    sessao.usuario = {
      ...sessao.usuario!,
      vinculos: [
        { estudoId: 'a', estudoTitulo: 'Estudo A', papel: 'PESQUISADOR' },
        { estudoId: 'b', estudoTitulo: 'Estudo B', papel: 'PARTICIPANTE' },
      ],
    }
    render(
      <SessaoContext.Provider value={sessao}>
        <MemoryRouter>
          <EstudosPage />
        </MemoryRouter>
      </SessaoContext.Provider>,
    )

    expect(await screen.findByRole('note')).toHaveTextContent('No estudo "Estudo B" você participa pelo aplicativo')
    expect(screen.queryByText(/"Estudo A" você participa/)).not.toBeInTheDocument()
  })

  it('sem vínculo de participante, nenhuma nota', async () => {
    render(
      <SessaoContext.Provider value={sessaoDe('PESQUISADOR')}>
        <MemoryRouter>
          <EstudosPage />
        </MemoryRouter>
      </SessaoContext.Provider>,
    )

    expect(await screen.findByText('Nenhum estudo cadastrado.')).toBeInTheDocument()
    expect(screen.queryByRole('note')).not.toBeInTheDocument()
  })
})
