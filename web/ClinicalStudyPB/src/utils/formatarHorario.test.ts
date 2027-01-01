import { describe, expect, it } from 'vitest'
import { formatarDuracaoHorario, formatarDuracaoVisita } from './duracaoVisita'
import { calcularTerminoPrevisto, formatarIntervalo } from './formatarHorario'

describe('formatarHorario (RQ-T182-01)', () => {
  it('formata um intervalo no mesmo dia sem converter o fuso da API', () => {
    const inicio = '2026-12-29T09:00:00-03:00'
    const termino = '2026-12-29T10:00:00-03:00'
    expect(formatarIntervalo(inicio, termino)).toBe('09:00 – 10:00')
    expect(formatarIntervalo(inicio, termino, true)).toBe('29/12/2026 09:00 – 10:00')
  })

  it('inclui ambas as datas quando o intervalo passa da meia-noite', () => {
    const inicio = '2026-12-31T23:30:00-03:00'
    const termino = '2027-01-01T00:30:00-03:00'
    expect(formatarIntervalo(inicio, termino)).toBe('31/12/2026 23:30 – 01/01/2027 00:30')
    expect(formatarIntervalo(inicio, termino, true)).toBe('31/12/2026 23:30 – 01/01/2027 00:30')
  })

  it('não inventa um término se o agendamento ou o término não estiver disponível', () => {
    expect(formatarIntervalo(null, null, true)).toBe('—')
    expect(formatarIntervalo('2026-12-29T09:00:00-03:00', null, true)).toBe('29/12/2026 09:00')
  })

  it.each([
    [1, '1 min'],
    [59, '59 min'],
    [60, '1 h'],
    [90, '1 h 30 min'],
    [120, '2 h'],
    [1440, '24 h'],
  ])('formata a duração de %i minutos como %s', (duracao, esperado) => {
    expect(formatarDuracaoHorario(duracao)).toBe(esperado)
  })

  it('preserva a convenção de duração dos cartões de visitas previstas (T179)', () => {
    expect(formatarDuracaoVisita(60)).toBe('60 min')
    expect(formatarDuracaoVisita(119)).toBe('119 min')
    expect(formatarDuracaoVisita(125)).toBe('2 h 5 min')
  })
})

describe('calcularTerminoPrevisto (RQ-T182-02)', () => {
  it.each([
    ['2026-12-29T09:30', 60, '2026-12-29T10:30'],
    ['2026-12-31T23:30', 45, '2027-01-01T00:15'],
    ['2026-12-31T09:00', 1440, '2027-01-01T09:00'],
  ])('soma minutos à data/hora local %s (%i min)', (inicio, duracao, esperado) => {
    expect(calcularTerminoPrevisto(inicio, duracao)).toBe(esperado)
  })

  it.each([
    ['', 60],
    ['2026-12-29T', 60],
    ['2026-02-30T10:00', 60],
    ['2026-12-29T24:00', 60],
    ['2026-12-29T09:30', 0],
    ['2026-12-29T09:30', 1441],
  ])('não exibe prévia inválida para %s (%i min)', (inicio, duracao) => {
    expect(calcularTerminoPrevisto(inicio, duracao)).toBeNull()
  })
})
