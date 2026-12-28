export const DURACAO_MINIMA = 1
export const DURACAO_MAXIMA = 1440
export const DURACAO_PADRAO = 60
export const MENSAGEM_DURACAO_INVALIDA = 'A duração deve ser de 1 a 1440 minutos.'

export function duracaoValida(minutos: number): boolean {
  return Number.isInteger(minutos) && minutos >= DURACAO_MINIMA && minutos <= DURACAO_MAXIMA
}

export function formatarDuracaoVisita(minutos: number): string {
  if (minutos < 120) return `${minutos} min`
  const horas = Math.floor(minutos / 60)
  const restantes = minutos % 60
  return restantes === 0 ? `${horas} h` : `${horas} h ${restantes} min`
}
