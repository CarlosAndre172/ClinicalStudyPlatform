import { ApiE2E, contaComDoisPapeis } from '../support/api'
import { capturar } from '../support/capturas'
import { sufixoUnico } from '../support/unico'
import { expect, test } from '../fixtures'

// RF31 (T177, RQ-T177-03): a mesma conta é pesquisadora no Estudo A e participante no Estudo B. O cenário é montado
// pela API (o CI não carrega o perfil demo); a conta entra pela tela de login, sem sessão salva. A parte do
// participante (o B no aplicativo) é o fluxo Maestro .maestro/fluxo-papeis.yaml e a API.

test.describe('conta de dois papéis', { tag: '@regressao' }, () => {
  test('pesquisa no A com as abas do pesquisador; no B (participante) a web mostra "Acesso negado" e a API responde 404', async ({
    page,
    paginaLogin,
    paginaPapeis,
  }) => {
    const conta = await contaComDoisPapeis(sufixoUnico())

    await paginaLogin.goto()
    await paginaLogin.login(conta.email, conta.senha)
    await paginaLogin.expectLoggedIn()

    // Estudo A: o detalhe com as abas do pesquisador (e sem Candidatos, que é do coordenador)
    await paginaPapeis.abrirEstudo(conta.estudoA.id)
    await paginaPapeis.expectAbasDoPesquisador()
    await expect(page.getByRole('heading', { level: 1, name: conta.estudoA.titulo })).toBeVisible()
    await paginaPapeis.rolarParaOTopo()
    await capturar(page, 'rf31-estudo-a')

    // Estudo B pela URL: sem acesso na web, com a nota do aplicativo
    await paginaPapeis.abrirEstudo(conta.estudoB.id, 'participantes')
    await paginaPapeis.expectSemAcessoComoParticipante(conta.estudoB.titulo)
    await paginaPapeis.rolarParaOTopo()
    await capturar(page, 'rf31-sem-acesso-b')

    // a lista de estudos mostra só o A, com a nota do B
    await paginaPapeis.expectNotaNaListaDeEstudos(conta.estudoB.titulo)
    await expect(page.getByRole('link', { name: conta.estudoA.titulo })).toBeVisible()
    await expect(page.getByRole('link', { name: conta.estudoB.titulo })).toHaveCount(0)

    // a regra vale na API: 404 no B, 200 no A; no /api/me, só a participação do B
    const api = await ApiE2E.comoParticipante(conta.email, conta.senha)
    try {
      expect(await api.statusDoEstudo(conta.estudoB.id)).toBe(404)
      expect(await api.statusDoEstudo(conta.estudoA.id)).toBe(200)
      const vinculos = await api.meusVinculos()
      expect(vinculos.map((v) => `${v.estudoId}:${v.papel}`).sort()).toEqual(
        [`${conta.estudoA.id}:PESQUISADOR`, `${conta.estudoB.id}:PARTICIPANTE`].sort(),
      )
      expect((await api.meuEstudo(conta.estudoB.id)).situacaoParticipacao).toBe('ATIVO')
    } finally {
      await api.encerrar()
    }
  })
})
