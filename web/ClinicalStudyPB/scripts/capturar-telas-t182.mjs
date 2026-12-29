// Capturas das telas reais com API simulada, sem gravações no backend.
// Execute com npm run dev na Web e, para o Mobile, Expo Web em modo mocks.
import { mkdirSync } from 'node:fs'
import { resolve } from 'node:path'
import { chromium, expect } from '@playwright/test'

const WEB = process.env.WEB_URL ?? 'http://127.0.0.1:5173'
const MOBILE = process.env.MOBILE_URL ?? 'http://localhost:8082'
const SAIDA = resolve(process.env.PASTA_SAIDA ?? '../../docs/imagens/sprint5')
const estudoId = '3f6c1a52-0d1e-4c8b-9a77-5b2e8d4f1c90'
const participacaoId = 'd6300000-0000-4000-8000-000000001921'
const estudo = {
  id: estudoId, titulo: 'Estudo de Hipertensão Leve',
  objetivo: 'Avaliar a adesão ao tratamento em adultos com hipertensão leve.',
  responsavel: { id: 'u-pesq', nome: 'Ana Pesquisadora', email: 'ana@clinicalstudy.test' },
  dataInicio: '2026-11-01', dataFim: '2027-03-31', limiteParticipantes: 30, status: 'RECRUTAMENTO',
}
const participante = {
  participacaoId, candidatoId: 'cand-1', codigo: 'CAND-001', nomeFicticio: 'Pessoa Teta (Fictícia)',
  dataInclusao: '2026-11-26', visitasPrevistas: 2, visitasAgendadas: 1, situacaoParticipacao: 'ATIVO',
}
const agenda = [
  {
    visitaAgendadaId: 'va-1', participacaoId, participanteCodigo: participante.codigo,
    participanteNome: participante.nomeFicticio, visitaPlanejadaId: 'vp-1', visitaNome: 'Retorno 30 dias',
    dataHora: '2026-12-29T09:30:00-03:00', dataHoraTermino: '2026-12-29T10:30:00-03:00',
    duracaoMinutos: 60, situacao: 'AGENDADA', presencaConfirmadaEm: null,
  },
  {
    visitaAgendadaId: 'va-2', participacaoId: 'part-2', participanteCodigo: 'CAND-002',
    participanteNome: 'Pessoa Iota (Fictícia)', visitaPlanejadaId: 'vp-1', visitaNome: 'Retorno 30 dias',
    dataHora: '2026-12-29T23:30:00-03:00', dataHoraTermino: '2026-12-30T00:15:00-03:00',
    duracaoMinutos: 45, situacao: 'AGENDADA', presencaConfirmadaEm: null,
  },
]
const visitas = [
  {
    visitaPlanejadaId: 'vp-1', nome: 'Retorno 30 dias', ordem: 1, diaPrevisto: 30, tolerancia: 5,
    dataSugerida: '2026-12-26', janelaInicio: '2026-12-21', janelaFim: '2026-12-31',
    duracaoMinutos: 60, dataHoraTermino: agenda[0].dataHoraTermino,
    agendamento: { ...agenda[0], id: 'va-1', estudoId, janelaInicio: '2026-12-21', janelaFim: '2026-12-31' },
  },
  {
    visitaPlanejadaId: 'vp-2', nome: 'Retorno 60 dias', ordem: 2, diaPrevisto: 60, tolerancia: 7,
    dataSugerida: '2027-01-25', janelaInicio: '2027-01-18', janelaFim: '2027-02-01',
    duracaoMinutos: 60, dataHoraTermino: null, agendamento: null,
  },
]
const conflito = {
  erro: 'Conflito de horário', codigo: 'CONFLITO_DE_HORARIO',
  detalhes: {
    visitaAgendadaId: 'va-3', visitaNome: 'Retorno A', estudoTitulo: 'Estudo de demonstração B',
    dataHora: '2027-01-25T09:00:00-03:00', dataHoraTermino: '2027-01-25T10:00:00-03:00',
  },
}

mkdirSync(SAIDA, { recursive: true })
const browser = await chromium.launch({
  ...(process.env.CHROMIUM_PATH ? { executablePath: process.env.CHROMIUM_PATH } : {}),
})
try {
  const contexto = await browser.newContext({ serviceWorkers: 'block', viewport: { width: 1440, height: 1000 }, locale: 'pt-BR', timezoneId: 'America/Sao_Paulo' })
  const pagina = await contexto.newPage()
  pagina.setDefaultTimeout(30_000)
  await pagina.route((url) => url.pathname.startsWith('/api/'), async (route) => {
    const caminho = new URL(route.request().url()).pathname
    const metodo = route.request().method()
    let dados
    let status = 200
    const cors = {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type, Authorization',
    }
    if (metodo === 'OPTIONS') return route.fulfill({ status: 204, headers: cors })
    if (caminho === '/api/auth/login') dados = { token: 'mock.' + Buffer.from('{}').toString('base64url') + '.mock' }
    else if (caminho === '/api/auth/me') dados = { id: 'u-coord', nome: 'Coordenador Demo', email: 'demo.coordenador@clinicalstudy.test', perfil: 'COORDENADOR' }
    else if (caminho === '/api/estudos') dados = [estudo]
    else if (caminho === '/api/estudos/' + estudoId) dados = estudo
    else if (caminho.endsWith('/solicitacoes/pendentes')) dados = { total: 0 }
    else if (caminho.endsWith('/historico-status')) dados = []
    else if (caminho.endsWith('/agenda/participantes')) dados = [participante]
    else if (caminho.endsWith('/agenda')) dados = { conteudo: agenda, pagina: 0, tamanho: 20, totalElementos: 2, totalPaginas: 1 }
    else if (caminho === '/api/participacoes/' + participacaoId + '/visitas') dados = visitas
    else if (caminho === '/api/participacoes/' + participacaoId + '/visitas-agendadas' && metodo === 'POST') {
      expect(route.request().postDataJSON()).toEqual({ visitaPlanejadaId: 'vp-2', dataHora: '2027-01-25T09:30' })
      dados = conflito
      status = 409
    } else {
      console.warn('API simulada: rota não prevista:', metodo, caminho)
      dados = { erro: 'Rota não simulada' }
      status = 404
    }
    await route.fulfill({ status, json: dados, headers: cors })
  })
  await pagina.goto(WEB + '/login')
  await pagina.getByLabel('E-mail').fill('demo.coordenador@clinicalstudy.test')
  await pagina.getByLabel('Senha', { exact: true }).fill('senha-de-teste')
  await pagina.getByRole('button', { name: 'Entrar' }).click()
  await pagina.getByRole('button', { name: 'Sair' }).waitFor()
  await pagina.goto(WEB + '/estudos/' + estudoId + '/agenda')
  await expect(pagina.getByText('29/12/2026 09:30 – 10:30')).toBeVisible()
  await expect(pagina.getByText('29/12/2026 23:30 – 30/12/2026 00:15')).toBeVisible()
  await pagina.evaluate(() => window.scrollTo(0, 0));
  await pagina.screenshot({ path: resolve(SAIDA, 't182-web-agenda.png'), fullPage: true })
  await pagina.goto(WEB + '/estudos/' + estudoId + '/participantes/' + participacaoId + '/agendamento')
  await pagina.getByRole('button', { name: 'Agendar Retorno 60 dias' }).click()
  const formulario = pagina.getByRole('form', { name: 'Agendar Retorno 60 dias' })
  await formulario.getByLabel('Data').fill('2027-01-25')
  await formulario.getByLabel('Hora').fill('09:30')
  await expect(formulario.getByText('Término previsto: 25/01/2027 10:30 · Duração: 1 h')).toBeVisible()
  await pagina.evaluate(() => window.scrollTo(0, 0));
  await pagina.screenshot({ path: resolve(SAIDA, 't182-web-termino-previsto.png'), fullPage: true })
  await formulario.getByRole('button', { name: 'Salvar' }).click()
  const alerta = formulario.getByRole('alert')
  await expect(alerta).toContainText('Conflito com «Retorno A» do estudo «Estudo de demonstração B» (25/01/2027 09:00 – 10:00)')
  await expect(formulario.getByLabel('Data')).toHaveValue('2027-01-25')
  await expect(formulario.getByLabel('Hora')).toHaveValue('09:30')
  await expect(formulario.getByLabel('Hora')).toBeFocused()
  const alertaId = await alerta.getAttribute('id')
  expect(alertaId).toBeTruthy()
  await expect(formulario.getByLabel('Hora')).toHaveAttribute('aria-describedby', alertaId)
  await expect(formulario.getByLabel('Data')).toHaveAttribute('aria-describedby', alertaId)
  await pagina.evaluate(() => window.scrollTo(0, 0));
  await pagina.screenshot({ path: resolve(SAIDA, 't182-web-conflito.png'), fullPage: true })
  await contexto.close()
  console.log('Capturas Web concluídas.')
  if (process.env.SOMENTE_WEB !== 'true') {
    const app = await browser.newPage({ viewport: { width: 390, height: 844 }, locale: 'pt-BR', timezoneId: 'America/Sao_Paulo', isMobile: true, hasTouch: true, deviceScaleFactor: 2 })
    await app.goto(MOBILE)
    await app.getByTestId('campo-email').fill('participante@clinicalstudy.test')
    await app.getByTestId('campo-senha').fill('senha-de-teste')
    await app.getByTestId('botao-entrar').click()
    await app.getByText('Visitas', { exact: true }).last().click()
    await expect(app.getByText(/09:30.*10:30/).filter({ visible: true }).first()).toBeVisible()
    await app.screenshot({ path: resolve(SAIDA, 't182-mobile-proximas.png') })
    await app.getByTestId('cartao-visita').filter({ hasText: 'Retorno 30 dias' }).click()
    await expect(app.getByText(/09:30.*10:30/).filter({ visible: true }).first()).toBeVisible()
    await expect(app.getByText(/1 h/).filter({ visible: true }).first()).toBeVisible()
    await app.screenshot({ path: resolve(SAIDA, 't182-mobile-detalhe.png') })
    console.log('Capturas Expo Web concluídas.')
  }
} finally {
  await browser.close()
}
