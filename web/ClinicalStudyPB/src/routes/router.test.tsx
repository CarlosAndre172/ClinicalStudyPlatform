import { render, screen, within } from '@testing-library/react'
import { AxiosError, AxiosHeaders, type AxiosResponse } from 'axios'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { solicitacoesApi } from '../api/solicitacoes'
import { SessaoContext, type Sessao } from '../contexts/sessao'
import { estudosApi } from '../services/recursos'
import type { Estudo } from '../types/estudo'
import type { PerfilUsuario, VinculoDaSessao } from '../types/usuario'
import { rotas } from './router'

// RF31 (T176, RQ-T176-07): menu, rotas e abas pela conta e pelo papel em cada estudo. A API é substituída por dublês
// que respondem como a T173: 404 no estudo em que a conta não tem papel de leitura.
vi.mock('../services/recursos', () => ({
  autenticacaoApi: {},
  usuariosApi: {},
  estudosApi: { listar: vi.fn(), buscar: vi.fn() },
}))

vi.mock('../api/painel', async () => {
  const { painelVazio } = await import('../pages/estudos/detalhe/painel/painelFixture')
  return { painelApi: { doEstudo: vi.fn().mockResolvedValue(painelVazio), resumoDosEstudos: vi.fn().mockResolvedValue([]) } }
})

vi.mock('../api/vinculos', () => ({ vinculosApi: { doEstudo: vi.fn().mockResolvedValue([]) } }))

vi.mock('../api/solicitacoes', () => ({
  solicitacoesApi: { listar: vi.fn(), pendentes: vi.fn(), atender: vi.fn(), recusar: vi.fn() },
}))

const buscar = vi.mocked(estudosApi.buscar)

function estudo(id: string, titulo: string): Estudo {
  return {
    id,
    titulo,
    objetivo: 'Objetivo fictício.',
    responsavel: { id: 'u-pesq', nome: 'Ana Pesquisadora', email: 'ana@clinicalstudy.test' },
    dataInicio: '2026-11-01',
    dataFim: '2027-03-31',
    limiteParticipantes: 30,
    status: 'EXECUCAO',
  }
}

const A = estudo('aaaaaaaa-0000-4000-8000-00000000000a', 'Demo - Papéis por estudo A')
const B = estudo('bbbbbbbb-0000-4000-8000-00000000000b', 'Demo - Papéis por estudo B')

const DOIS_PAPEIS: VinculoDaSessao[] = [
  { estudoId: A.id, estudoTitulo: A.titulo, papel: 'PESQUISADOR' },
  { estudoId: B.id, estudoTitulo: B.titulo, papel: 'PARTICIPANTE' },
]

function naoEncontrado(id: string): AxiosError {
  const resposta = {
    status: 404,
    statusText: '',
    data: { erro: `Estudo não encontrado: ${id}` },
    headers: {},
    config: { headers: new AxiosHeaders() },
  } as AxiosResponse
  return new AxiosError('404', 'ERR_BAD_REQUEST', undefined, undefined, resposta)
}

/** Dublê da API: devolve só os estudos em `legiveis`; os demais respondem 404, como a camada 2 da T173. */
function apiLe(...legiveis: Estudo[]) {
  buscar.mockImplementation(async (id: string) => {
    const achado = legiveis.find((e) => e.id === id)
    if (!achado) throw naoEncontrado(id)
    return achado
  })
}

function renderizar(perfil: PerfilUsuario, caminho: string, vinculos: VinculoDaSessao[] = []) {
  const sessao: Sessao = {
    usuario: { id: 'u-1', nome: 'Conta de teste', email: 'teste@clinicalstudy.test', perfil, vinculos },
    carregando: false,
    entrar: vi.fn(),
    sair: vi.fn(),
  }
  const router = createMemoryRouter(rotas, { initialEntries: [caminho] })
  render(
    <SessaoContext.Provider value={sessao}>
      <RouterProvider router={router} />
    </SessaoContext.Provider>,
  )
  return router
}

function itensDoMenu(): string[] {
  const menu = screen.getByRole('navigation', { name: 'Menu principal' })
  return within(menu)
    .getAllByRole('link')
    .map((link) => link.textContent ?? '')
}

describe('rotas por papel (RF31, T176)', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    apiLe(A)
    vi.mocked(solicitacoesApi.pendentes).mockResolvedValue({ total: 0, reagendamento: 0, retirada: 0 })
    vi.mocked(solicitacoesApi.listar).mockResolvedValue({
      conteudo: [],
      pagina: 0,
      tamanho: 20,
      totalElementos: 0,
      totalPaginas: 0,
    })
  })

  it('o menu segue o perfil da conta: a de dois papéis vê Início e Estudos, sem Usuários', async () => {
    renderizar('PESQUISADOR', '/inicio', DOIS_PAPEIS)

    await screen.findByRole('navigation', { name: 'Menu principal' })
    expect(itensDoMenu()).toEqual(['Início', 'Estudos'])
  })

  it.each([
    ['ADMINISTRADOR', ['Início', 'Usuários']],
    ['COORDENADOR', ['Início', 'Estudos']],
  ] as const)('o menu do %s não muda com o RF31', async (perfil, itens) => {
    renderizar(perfil, '/inicio')

    await screen.findByRole('navigation', { name: 'Menu principal' })
    expect(itensDoMenu()).toEqual(itens)
  })

  it('no Estudo A (pesquisadora) a conta abre a aba do pesquisador', async () => {
    renderizar('PESQUISADOR', `/estudos/${A.id}/resumo`, DOIS_PAPEIS)

    expect(await screen.findByRole('heading', { level: 2, name: 'Resumo' })).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Seções do estudo' })).toBeInTheDocument()
  })

  it('no Estudo A a aba do coordenador continua fechada para ela (Candidatos)', async () => {
    renderizar('PESQUISADOR', `/estudos/${A.id}/candidatos`, DOIS_PAPEIS)

    expect(await screen.findByRole('heading', { level: 1, name: 'Acesso negado' })).toBeInTheDocument()
    expect(screen.getByText('Seu papel neste estudo não dá acesso a esta seção.')).toBeInTheDocument()
  })

  it.each(['resumo', 'criterios', 'candidatos', 'participantes', 'agenda', 'solicitacoes'])(
    'no Estudo B (participante) a URL direta da aba %s mostra a nota do aplicativo, sem abas',
    async (aba) => {
      renderizar('PESQUISADOR', `/estudos/${B.id}/${aba}`, DOIS_PAPEIS)

      expect(await screen.findByText(/No estudo "Demo - Papéis por estudo B" você participa pelo aplicativo/))
        .toBeInTheDocument()
      expect(screen.queryByRole('navigation', { name: 'Seções do estudo' })).not.toBeInTheDocument()
    },
  )

  it('mesmo se a API devolvesse o Estudo B, o papel de participante não abre aba nenhuma', async () => {
    apiLe(A, B)
    renderizar('PESQUISADOR', `/estudos/${B.id}/solicitacoes`, DOIS_PAPEIS)

    expect(await screen.findByText('Seu papel neste estudo não dá acesso a esta seção.')).toBeInTheDocument()
    const abas = screen.getByRole('navigation', { name: 'Seções do estudo' })
    expect(within(abas).queryAllByRole('link')).toHaveLength(0)
    expect(screen.queryByRole('link', { name: 'Editar dados' })).not.toBeInTheDocument()
  })

  it.each([A, B])('o coordenador abre as abas dele nos dois estudos, sem vínculo ($titulo)', async (alvo) => {
    apiLe(A, B)
    renderizar('COORDENADOR', `/estudos/${alvo.id}/solicitacoes`)

    expect(await screen.findByRole('heading', { level: 2, name: 'Solicitações' })).toBeInTheDocument()
  })

  it('pesquisador sem papel no estudo: "Acesso negado" pedindo o vínculo ao administrador', async () => {
    renderizar('PESQUISADOR', `/estudos/${B.id}/resumo`, [])

    expect(await screen.findByText(/Você não tem papel neste estudo/)).toBeInTheDocument()
  })

  it.each([
    ['ADMINISTRADOR', `/estudos/${A.id}/resumo`, []],
    ['PARTICIPANTE', '/estudos', [{ estudoId: B.id, estudoTitulo: B.titulo, papel: 'PARTICIPANTE' }]],
    ['PESQUISADOR', '/usuarios', DOIS_PAPEIS],
  ] as [PerfilUsuario, string, VinculoDaSessao[]][])(
    '%s em %s: "Acesso negado" pelo perfil',
    async (perfil, caminho, vinculos) => {
      renderizar(perfil, caminho, vinculos)

      expect(await screen.findByRole('heading', { level: 1, name: 'Acesso negado' })).toBeInTheDocument()
      expect(buscar).not.toHaveBeenCalled()
    },
  )
})
