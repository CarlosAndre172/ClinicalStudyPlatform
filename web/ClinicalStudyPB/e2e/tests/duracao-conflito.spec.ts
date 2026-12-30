import { expect } from '@playwright/test'
import { comoPerfil, test } from '../fixtures'
import { ApiE2E } from '../support/api'
import { capturar } from '../support/capturas'
import { nomeFicticio, sufixoUnico } from '../support/unico'

const PRIMEIRA = 'Triagem RF23'
const SEGUNDA = 'Retorno RF23'

test.describe('Duração e conflito de horários (RF23)', { tag: ['@smoke', '@regressao'] }, () => {
  test.use(comoPerfil('COORDENADOR'))

  test('recusa sobreposição e aceita início exatamente no término', async ({ page, paginaAgendamento }, testInfo) => {
    const pesquisador = await ApiE2E.como('PESQUISADOR')
    try {
      const coordenador = await ApiE2E.como('COORDENADOR')
      try {
        const estudoId = await pesquisador.criarEstudo(`Estudo RF23 ${sufixoUnico()}`)
        await pesquisador.criarCriterio(estudoId, 'INCLUSAO', 'Idade adulta', 'Candidato com 18 anos ou mais')
        // Dias previstos distintos (RF06), mas janelas sobrepostas no dia 2.
        const primeiraId = await pesquisador.criarVisita(estudoId, PRIMEIRA, 2, 0, 60)
        const segundaId = await pesquisador.criarVisita(estudoId, SEGUNDA, 3, 1, 30)
        await pesquisador.avancar(estudoId, 'RECRUTAMENTO')
        const { participacaoId, codigo } = await coordenador.participanteIncluido(estudoId, nomeFicticio('Participante RF23'))
        const previstas = await coordenador.visitasDoParticipante(participacaoId)
        const data = previstas.find((v) => v.visitaPlanejadaId === primeiraId)!.dataSugerida
        const primeiraAgendadaId = await coordenador.agendar(participacaoId, primeiraId, `${data}T10:00`)
        const endpoint = `/api/participacoes/${participacaoId}/visitas-agendadas`
        const respostaAgendamento = () => page.waitForResponse((r) =>
          new URL(r.url()).pathname === endpoint && r.request().method() === 'POST')
        const evidencia = (nome: string) => capturar(page, `${nome}-${testInfo.repeatEachIndex}`)

        await paginaAgendamento.abrirPelaLista(estudoId, codigo)
        await paginaAgendamento.expectSituacao(PRIMEIRA, 'Agendada')
        await paginaAgendamento.expectSituacao(SEGUNDA, 'Não agendada')
        await paginaAgendamento.rolarParaOTopo()
        await evidencia('rf23-duracao')

        const rejeicao = respostaAgendamento()
        await paginaAgendamento.tentarAgendarComConflito(SEGUNDA, data, '10:30', PRIMEIRA)
        const conflito = await rejeicao
        expect(conflito.status()).toBe(409)
        expect(await conflito.json()).toMatchObject({ codigo: 'CONFLITO_DE_HORARIO' })
        const aposConflito = await coordenador.visitasDoParticipante(participacaoId)
        expect(aposConflito.find((v) => v.visitaPlanejadaId === segundaId)?.agendamento).toBeNull()
        await paginaAgendamento.rolarParaOTopo()
        await evidencia('rf23-conflito')

        const aceitacao = respostaAgendamento()
        await paginaAgendamento.corrigirHorarioEAgendar(SEGUNDA, '11:00')
        expect((await aceitacao).status()).toBe(201)
        await paginaAgendamento.expectSituacao(SEGUNDA, 'Agendada')
        const persistidas = await coordenador.visitasDoParticipante(participacaoId)
        expect(persistidas).toHaveLength(2)
        for (const [id, duracao, inicio, termino] of [
          [primeiraId, 60, '10:00', '11:00'],
          [segundaId, 30, '11:00', '11:30'],
        ] as const) {
          const visita = persistidas.find((v) => v.visitaPlanejadaId === id)
          expect(visita?.duracaoMinutos).toBe(duracao)
          expect(visita?.dataHoraTermino).toContain(`${data}T${termino}`)
          expect(visita?.agendamento).toMatchObject({ situacao: 'AGENDADA', duracaoMinutos: duracao })
          expect(visita?.agendamento?.dataHora).toContain(`${data}T${inicio}`)
          expect(visita?.agendamento?.dataHoraTermino).toContain(`${data}T${termino}`)
        }
        expect(persistidas.find((v) => v.visitaPlanejadaId === primeiraId)?.agendamento?.id).toBe(primeiraAgendadaId)
        await paginaAgendamento.rolarParaOTopo()
        await evidencia('rf23-horario-livre')
      } finally {
        await coordenador.encerrar()
      }
    } finally {
      await pesquisador.encerrar()
    }
  })
})
