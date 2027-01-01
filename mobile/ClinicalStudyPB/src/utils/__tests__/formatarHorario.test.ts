import { formatarDuracaoHorario, formatarIntervalo, formatarIntervaloPorExtenso } from '@/utils/formatarHorario';

describe('formatarHorario (RQ-T182-05)', () => {
  it('formata o intervalo no fuso da aplicação, sem converter para o fuso do dispositivo', () => {
    expect(formatarIntervalo('2026-11-24T09:30:00-03:00', '2026-11-24T10:30:00-03:00')).toBe('24/11/2026 09:30 – 10:30');
    expect(formatarIntervalo('2026-11-24T09:30:00+05:30', '2026-11-24T10:30:00+05:30')).toBe('24/11/2026 09:30 – 10:30');
    expect(formatarIntervaloPorExtenso('2026-11-24T09:30:00+05:30', '2026-11-24T10:30:00+05:30')).toBe(
      'terça-feira, 24 de novembro às 09:30 até 10:30',
    );
  });

  it('inclui as duas datas quando o término ocorre no dia seguinte', () => {
    expect(formatarIntervalo('2026-12-31T23:30:00-03:00', '2027-01-01T00:30:00-03:00')).toBe(
      '31/12/2026 23:30 – 01/01/2027 00:30',
    );
    expect(formatarIntervaloPorExtenso('2026-12-31T23:30:00-03:00', '2027-01-01T00:30:00-03:00')).toBe(
      'quinta-feira, 31 de dezembro às 23:30 até sexta-feira, 1 de janeiro às 00:30',
    );
  });

  it('não inventa o horário de término se o dado estiver ausente', () => {
    expect(formatarIntervalo(null, null)).toBe('—');
    expect(formatarIntervalo('2026-11-24T09:30:00-03:00', undefined)).toBe('24/11/2026 09:30');
    expect(formatarIntervaloPorExtenso('2026-11-24T09:30:00-03:00', null)).toBe(
      'terça-feira, 24 de novembro às 09:30',
    );
  });

  it.each([[1, '1 min'], [30, '30 min'], [60, '1 h'], [90, '1 h 30 min'], [1440, '24 h']])(
    'formata %i minutos como %s',
    (minutos, esperado) => expect(formatarDuracaoHorario(minutos)).toBe(esperado),
  );

  it.each([null, undefined, 0, -1, 1441])('não inventa duração ausente ou inválida (%p)', (minutos) => {
    expect(formatarDuracaoHorario(minutos)).toBe('—');
  });
});
