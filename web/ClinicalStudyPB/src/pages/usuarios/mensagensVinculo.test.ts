import { describe, expect, it } from 'vitest'
import { erroHttp } from '../../test/ambiente'
import { interpretarErroDeVinculo, mensagemDeVinculoEstudo } from './mensagensVinculo'

describe('mensagemDeVinculoEstudo (RQ-T174-10)', () => {
  it.each([
    ['VINCULO_DUPLICADO', /já é pesquisadora deste estudo/],
    ['PAPEL_CONFLITANTE_NO_ESTUDO', /único papel em cada estudo/],
    ['CONTA_INATIVA', /desativada/],
    ['PERFIL_INCOMPATIVEL_COM_O_PAPEL', /perfil pesquisador/],
    ['PAPEL_NAO_GERENCIAVEL', /coordenação/],
    ['ULTIMO_PESQUISADOR_DO_ESTUDO', /único pesquisador do estudo/],
  ])('traduz %s', (codigo, esperado) => {
    expect(mensagemDeVinculoEstudo(codigo, 'servidor')).toMatch(esperado)
  })

  it('sem código conhecido usa o texto do servidor', () => {
    expect(mensagemDeVinculoEstudo('OUTRO', 'texto do servidor')).toBe('texto do servidor')
    expect(mensagemDeVinculoEstudo(undefined, 'texto do servidor')).toBe('texto do servidor')
  })
})

describe('interpretarErroDeVinculo (RQ-T174-08)', () => {
  it('erro do estudo escolhido vai para o campo e para a mensagem', () => {
    const erro = interpretarErroDeVinculo(erroHttp(409, 'duplicado', 'VINCULO_DUPLICADO'))
    expect(erro.estudo).toMatch(/já é pesquisadora/)
    expect(erro.geral).toMatch(/já é pesquisadora/)
  })

  it('erro da conta fica só na mensagem', () => {
    const erro = interpretarErroDeVinculo(erroHttp(409, 'inativa', 'CONTA_INATIVA'))
    expect(erro.estudo).toBeNull()
    expect(erro.geral).toMatch(/desativada/)
  })
})
