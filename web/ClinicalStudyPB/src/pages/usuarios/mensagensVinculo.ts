import { converterErro } from '../../api/erros'
import type { PapelVinculo } from '../../api/tipos'

export const rotulosPapelVinculo: Record<PapelVinculo, string> = {
  PESQUISADOR: 'Pesquisador',
  PARTICIPANTE: 'Participante',
}

// RQ-T174-10: mensagens por código das regras dos vínculos (seção 5 das convenções da Sprint 5)
const MENSAGENS_VINCULO_ESTUDO: Record<string, string> = {
  VINCULO_DUPLICADO: 'Esta conta já é pesquisadora deste estudo.',
  PAPEL_CONFLITANTE_NO_ESTUDO:
    'Esta conta já é participante deste estudo. Uma conta tem um único papel em cada estudo.',
  CONTA_INATIVA: 'Esta conta está desativada. Reative a conta antes de vinculá-la a um estudo.',
  PERFIL_INCOMPATIVEL_COM_O_PAPEL: 'Só uma conta de perfil pesquisador pode ser pesquisadora de um estudo.',
  PAPEL_NAO_GERENCIAVEL:
    'O vínculo de participante é feito pela coordenação, na ficha do participante, e não é alterado aqui.',
  ULTIMO_PESQUISADOR_DO_ESTUDO:
    'Este é o único pesquisador do estudo. Vincule outro pesquisador antes de remover este.',
}

/** Mensagem traduzida pelo código da regra; sem código conhecido, o texto que a API enviou. */
export function mensagemDeVinculoEstudo(codigo: string | undefined, mensagemDoServidor: string): string {
  return (codigo && MENSAGENS_VINCULO_ESTUDO[codigo]) || mensagemDoServidor
}

export type ErroVinculo = {
  // Erro do campo "Estudo" do formulário de adição (RQ-T174-08: erros da API no campo e como mensagem)
  estudo: string | null
  geral: string
}

/** Códigos que dizem respeito ao estudo escolhido vão para o campo; todos aparecem também como mensagem. */
export function interpretarErroDeVinculo(falha: unknown): ErroVinculo {
  const convertido = converterErro(falha)
  const geral = mensagemDeVinculoEstudo(convertido.codigo, convertido.mensagem)
  const doEstudo =
    convertido.codigo === 'VINCULO_DUPLICADO' ||
    convertido.codigo === 'PAPEL_CONFLITANTE_NO_ESTUDO' ||
    convertido.campos.estudoId !== undefined ||
    (convertido.status === 404 && /estudo/i.test(convertido.mensagem))
  return { estudo: doEstudo ? (convertido.campos.estudoId ?? geral) : null, geral }
}
