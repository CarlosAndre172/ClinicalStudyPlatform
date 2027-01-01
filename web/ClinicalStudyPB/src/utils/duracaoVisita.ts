export const DURACAO_MINIMA = 1
export const DURACAO_MAXIMA = 1440
export const DURACAO_PADRAO = 60
export const MENSAGEM_DURACAO_INVALIDA = 'A duração deve ser de 1 a 1440 minutos.'

export function duracaoValida(minutos: number): boolean {
  return Number.isInteger(minutos) && minutos >= DURACAO_MINIMA && minutos <= DURACAO_MAXIMA
}

// T179: os cartões de visitas previstas mantêm a convenção de minutos até 119.
export function formatarDuracaoVisita(minutos: number): string {
  return formatarDuracao(minutos, 120)
}

// T182: nas telas de horário, uma visita de 60 minutos é exibida como 1 h.
export function formatarDuracaoHorario(minutos: number): string {
  return formatarDuracao(minutos, 60)
}

function formatarDuracao(minutos: number, minimoParaHoras: number): string {
  if (minutos < minimoParaHoras) return `${minutos} min`
  const horas = Math.floor(minutos / 60)
  const restantes = minutos % 60
  return restantes === 0 ? `${horas} h` : `${horas} h ${restantes} min`
}
