import { formatarData } from '../../../../utils/datas'
import { useEstudoDetalhe } from '../contexto'
import { PainelEstudo } from '../painel/PainelEstudo'
import { VinculosDoEstudo } from '../resumo/VinculosDoEstudo'

// Aba Resumo: dados cadastrais do estudo vindos de GET /api/estudos/{id} (T39), os vínculos do estudo (RF31, T174,
// só consulta) e o painel de indicadores (RF21, T146)
export function AbaResumo() {
  const { estudo } = useEstudoDetalhe()

  return (
    <>
      <h2>Resumo</h2>
      <dl className="resumo-estudo">
        <dt>Objetivo</dt>
        <dd>{estudo.objetivo}</dd>
        <dt>Responsável</dt>
        <dd>{estudo.responsavel.nome}</dd>
        <dt>Período</dt>
        <dd>
          {formatarData(estudo.dataInicio)} a {formatarData(estudo.dataFim)}
        </dd>
        <dt>Limite de participantes</dt>
        <dd>{estudo.limiteParticipantes}</dd>
      </dl>
      <VinculosDoEstudo key={`vinculos-${estudo.id}`} estudoId={estudo.id} />
      <PainelEstudo key={estudo.id} estudoId={estudo.id} />
    </>
  )
}
