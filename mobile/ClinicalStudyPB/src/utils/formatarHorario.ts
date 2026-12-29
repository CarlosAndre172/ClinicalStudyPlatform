import { DATA_INVALIDA, formatarDataHoraDaApiPorExtenso } from './datas';

const FORMATO_DATA_HORA = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/;

function horarioValido(iso: string | null | undefined): iso is string {
  return typeof iso === 'string' && FORMATO_DATA_HORA.test(iso);
}

function formatarDataHoraDaApi(iso: string): string {
  const [ano, mes, dia] = iso.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano} ${iso.slice(11, 16)}`;
}

/** RF23: mesmo formato e fuso da agenda Web. O término vem da API, sem recalcular no app. */
export function formatarIntervalo(inicio: string | null | undefined, termino: string | null | undefined): string {
  if (!horarioValido(inicio)) return DATA_INVALIDA;
  const inicioFormatado = formatarDataHoraDaApi(inicio);
  if (!horarioValido(termino)) return inicioFormatado;
  const fimFormatado = inicio.slice(0, 10) === termino.slice(0, 10)
    ? termino.slice(11, 16)
    : formatarDataHoraDaApi(termino);
  return `${inicioFormatado} – ${fimFormatado}`;
}

/** Intervalo por extenso para manter a descrição acessível do cartão (RQ-T117-10). */
export function formatarIntervaloPorExtenso(inicio: string | null | undefined, termino: string | null | undefined): string {
  if (!horarioValido(inicio)) return 'data não informada';
  const inicioFormatado = formatarDataHoraDaApiPorExtenso(inicio);
  if (!horarioValido(termino)) return inicioFormatado;
  const fimFormatado = inicio.slice(0, 10) === termino.slice(0, 10)
    ? termino.slice(11, 16)
    : formatarDataHoraDaApiPorExtenso(termino);
  return `${inicioFormatado} até ${fimFormatado}`;
}

export function formatarDuracaoHorario(minutos: number | null | undefined): string {
  if (typeof minutos !== 'number' || !Number.isInteger(minutos) || minutos < 1 || minutos > 1440) return DATA_INVALIDA;
  if (minutos < 60) return `${minutos} min`;
  const horas = Math.floor(minutos / 60);
  const restantes = minutos % 60;
  return restantes === 0 ? `${horas} h` : `${horas} h ${restantes} min`;
}
