import { expect, type Page } from '@playwright/test'

// RF31 (T177): o que a conta de dois papéis vê na web em cada estudo. No estudo em que pesquisa, o detalhe com as abas
// do pesquisador; no estudo em que participa, "Acesso negado" com a nota de que ela participa pelo aplicativo.
export class PapeisPage {
  private readonly page: Page

  constructor(page: Page) {
    this.page = page
  }

  private readonly abas = () => this.page.getByRole('navigation', { name: 'Seções do estudo' })

  async abrirEstudo(estudoId: string, aba = 'resumo') {
    await this.page.goto(`/estudos/${estudoId}/${aba}`)
  }

  async expectAbasDoPesquisador() {
    await expect(this.abas()).toBeVisible()
    for (const aba of ['Resumo', 'Critérios', 'Visitas', 'Participantes', 'Agenda']) {
      await expect(this.abas().getByRole('link', { name: aba, exact: true })).toBeVisible()
    }
    await expect(this.abas().getByRole('link', { name: 'Candidatos', exact: true })).toHaveCount(0)
  }

  async expectSemAcessoComoParticipante(tituloDoEstudo: string) {
    await expect(this.page.getByRole('heading', { level: 1, name: 'Acesso negado' })).toBeVisible()
    await expect(this.page.getByText(`No estudo "${tituloDoEstudo}" você participa pelo aplicativo`)).toBeVisible()
    await expect(this.abas()).toHaveCount(0)
  }

  async expectNotaNaListaDeEstudos(tituloDoEstudo: string) {
    await this.page.goto('/estudos')
    await expect(this.page.getByRole('note').filter({ hasText: tituloDoEstudo })).toBeVisible()
  }

  /** Antes das capturas (como AgendaPage.rolarParaOTopo): a janela e os contêineres com rolagem voltam ao topo. */
  async rolarParaOTopo() {
    await this.page.evaluate(() => {
      window.scrollTo(0, 0)
      document.querySelectorAll<HTMLElement>('*').forEach((elemento) => {
        if (elemento.scrollTop > 0) elemento.scrollTop = 0
      })
    })
  }
}
