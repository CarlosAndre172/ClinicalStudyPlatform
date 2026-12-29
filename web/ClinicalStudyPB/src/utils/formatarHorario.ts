import { dataHoraParaData, dataHoraParaHora, formatarDataHora } from './datas'
import { duracaoValida } from './duracaoVisita'

const FORMATO_DATA_HORA = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/

/**
 * Formata o intervalo no fuso informado pela API, sem converter para o fuso do navegador.
 * A data do início pode ser exibida nas listagens; na virada do dia, ambas as datas aparecem.
 * Visitas sem agendamento não têm intervalo.
 */
export function formatarIntervalo(
  inicio: string | null | undefined,
  termino: string | null | undefined,
  incluirData = false,
): string {
  if (!inicio || !FORMATO_DATA_HORA.test(inicio)) return '—'
  const inicioFormatado = incluirData ? formatarDataHora(inicio) : dataHoraParaHora(inicio)
  if (!termino || !FORMATO_DATA_HORA.test(termino)) return inicioFormatado

  if (dataHoraParaData(inicio) !== dataHoraParaData(termino)) {
    return `${formatarDataHora(inicio)} – ${formatarDataHora(termino)}`
  }
  return `${inicioFormatado} – ${dataHoraParaHora(termino)}`
}

/**
 * Prévia do término para o formulário (data/hora local da aplicação, sem fuso).
 * UTC é usado apenas para aritmética de calendário, sem depender do navegador.
 * O servidor continua sendo a autoridade sobre o agendamento e conflitos.
 */
export function calcularTerminoPrevisto(inicioLocal: string, duracaoMinutos: number): string | null {
  if (!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(inicioLocal) || !duracaoValida(duracaoMinutos)) return null
  const inicio = new Date(`${inicioLocal}:00Z`)
  if (Number.isNaN(inicio.getTime()) || inicio.toISOString().slice(0, 16) !== inicioLocal) return null

  return new Date(inicio.getTime() + duracaoMinutos * 60_000).toISOString().slice(0, 16)
}
