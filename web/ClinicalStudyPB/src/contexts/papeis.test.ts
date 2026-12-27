import { describe, expect, it } from 'vitest'
import type { UsuarioSessao } from '../types/usuario'
import { estudosComoParticipante, papelNoEstudo, papelNoEstudoCarregado, podeNoEstudo } from './papeis'

const doisPapeis: UsuarioSessao = {
  id: 'u-1', nome: 'Pessoa Ípsilon', email: 'demo.doispapeis@clinicalstudy.test', perfil: 'PESQUISADOR',
  vinculos: [
    { estudoId: 'a', estudoTitulo: 'Estudo A', papel: 'PESQUISADOR' },
    { estudoId: 'b', estudoTitulo: 'Estudo B', papel: 'PARTICIPANTE' },
  ],
}

describe('papéis por estudo (RF31, T175, RQ-T175-04)', () => {
  it('a conta de dois papéis é pesquisadora no A, participante no B e sem papel no C', () => {
    expect(papelNoEstudo(doisPapeis, 'a')).toBe('PESQUISADOR')
    expect(papelNoEstudo(doisPapeis, 'b')).toBe('PARTICIPANTE')
    expect(papelNoEstudo(doisPapeis, 'c')).toBeNull()
  })

  it('o coordenador é coordenador em todo estudo e o administrador em nenhum', () => {
    const base = { id: 'x', nome: 'X', email: 'x@clinicalstudy.test', vinculos: [] }
    expect(papelNoEstudo({ ...base, perfil: 'COORDENADOR' }, 'qualquer')).toBe('COORDENADOR')
    expect(papelNoEstudo({ ...base, perfil: 'ADMINISTRADOR' }, 'qualquer')).toBeNull()
  })

  it('podeNoEstudo segue as abas do papel; o participante não abre aba na web', () => {
    expect(podeNoEstudo(doisPapeis, 'a', 'criterios')).toBe(true)
    expect(podeNoEstudo(doisPapeis, 'a', 'candidatos')).toBe(false)
    expect(podeNoEstudo(doisPapeis, 'b', 'resumo')).toBe(false)
    expect(podeNoEstudo(doisPapeis, 'c', 'resumo')).toBe(false)
  })

  it('estudo que a API já liberou vale como pesquisador mesmo sem o vínculo na sessão (vínculo novo)', () => {
    expect(papelNoEstudoCarregado(doisPapeis, 'c')).toBe('PESQUISADOR')
    expect(papelNoEstudoCarregado(doisPapeis, 'b')).toBe('PARTICIPANTE')
  })

  it('lista os estudos em que a conta participa, para a nota do aplicativo', () => {
    expect(estudosComoParticipante(doisPapeis).map((v) => v.estudoTitulo)).toEqual(['Estudo B'])
    expect(estudosComoParticipante({ ...doisPapeis, vinculos: undefined })).toEqual([])
  })
})
