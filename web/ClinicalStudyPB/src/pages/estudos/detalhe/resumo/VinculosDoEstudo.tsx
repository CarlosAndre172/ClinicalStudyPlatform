import { useCallback } from 'react'
import { vinculosApi } from '../../../../api/vinculos'
import { useCarregamento } from '../../../../hooks/useCarregamento'
import { rotulosPapelVinculo } from '../../../usuarios/mensagensVinculo'

// RF31 (T174, RQ-T174-09): bloco só de consulta da aba Resumo, com pesquisadores e participantes vinculados ao
// estudo. Sem botões (a edição é do administrador, na tela de Usuários) e sem e-mail de participante.
export function VinculosDoEstudo({ estudoId }: { estudoId: string }) {
  const carregar = useCallback(() => vinculosApi.doEstudo(estudoId), [estudoId])
  const { dados, erro, carregando } = useCarregamento(carregar)

  return (
    <section aria-labelledby="titulo-vinculos-estudo">
      <h3 id="titulo-vinculos-estudo">Pesquisadores e participantes</h3>
      {carregando && <p className="carregando">Carregando vínculos…</p>}
      {erro && (
        <p className="alerta alerta--erro" role="alert">
          {erro}
        </p>
      )}
      {dados && dados.length === 0 && <p>Nenhuma conta vinculada a este estudo.</p>}
      {dados && dados.length > 0 && (
        <ul>
          {dados.map((vinculo) => (
            <li key={vinculo.id}>
              {vinculo.usuarioNome} · {rotulosPapelVinculo[vinculo.papel]}
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
