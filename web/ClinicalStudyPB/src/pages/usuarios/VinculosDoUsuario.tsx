import { useCallback, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import type { VinculoResponse } from '../../api/tipos'
import { vinculosApi } from '../../api/vinculos'
import { Campo } from '../../components/ui/Campo'
import { useCarregamento } from '../../hooks/useCarregamento'
import { usuariosApi } from '../../services/recursos'
import { rotulosPerfil } from '../../types/usuario'
import { formatarData } from '../../utils/datas'
import { carregarEstudosDisponiveis } from './estudosDisponiveis'
import { interpretarErroDeVinculo, rotulosPapelVinculo } from './mensagensVinculo'

// RF31 (T174, RQ-T174-08): vínculos de uma conta com os estudos. Só o administrador; edição só para conta pesquisadora
export function VinculosDoUsuario() {
  const { id = '' } = useParams()
  const carregarConta = useCallback(() => usuariosApi.buscar(id), [id])
  const carregarVinculos = useCallback(() => vinculosApi.daConta(id), [id])
  const conta = useCarregamento(carregarConta)
  const vinculos = useCarregamento(carregarVinculos)
  const ehPesquisadora = conta.dados?.perfil === 'PESQUISADOR'

  const [mensagem, setMensagem] = useState<string | null>(null)
  const [removendo, setRemovendo] = useState<string | null>(null)

  async function remover(vinculo: VinculoResponse) {
    if (!window.confirm(`Remover o vínculo com o estudo "${vinculo.estudoTitulo}"?`)) return
    setMensagem(null)
    setRemovendo(vinculo.id)
    try {
      await vinculosApi.remover(vinculo.id)
      vinculos.recarregar()
    } catch (falha) {
      setMensagem(interpretarErroDeVinculo(falha).geral)
    } finally {
      setRemovendo(null)
    }
  }

  return (
    <>
      <div className="barra-titulo">
        <h1>Vínculos com estudos</h1>
        <Link to="/usuarios" className="botao botao--secundario">
          Voltar para usuários
        </Link>
      </div>

      {conta.carregando && <p className="carregando">Carregando conta…</p>}
      {conta.erro && (
        <p className="alerta alerta--erro" role="alert">
          {conta.erro}
        </p>
      )}
      {conta.dados && (
        <p>
          <strong>{conta.dados.nome}</strong> ({conta.dados.email}) · {rotulosPerfil[conta.dados.perfil]}
        </p>
      )}

      {mensagem && (
        <p className="alerta alerta--erro" role="alert">
          {mensagem}
        </p>
      )}
      {vinculos.carregando && <p className="carregando">Carregando vínculos…</p>}
      {vinculos.erro && (
        <p className="alerta alerta--erro" role="alert">
          {vinculos.erro}
        </p>
      )}
      {vinculos.dados && vinculos.dados.length === 0 && <p>Esta conta não tem vínculo com nenhum estudo.</p>}
      {vinculos.dados && vinculos.dados.length > 0 && (
        <div className="tabela-container">
          <table className="tabela">
            <thead>
              <tr>
                <th>Estudo</th>
                <th>Papel</th>
                <th>Desde</th>
                <th aria-label="Ações" />
              </tr>
            </thead>
            <tbody>
              {vinculos.dados.map((vinculo) => (
                <tr key={vinculo.id}>
                  <td>{vinculo.estudoTitulo}</td>
                  <td>{rotulosPapelVinculo[vinculo.papel]}</td>
                  <td>{formatarData(vinculo.criadoEm.slice(0, 10))}</td>
                  <td className="tabela__acoes">
                    {vinculo.papel === 'PESQUISADOR' && (
                      <button
                        type="button"
                        className="botao botao--perigo botao--pequeno"
                        onClick={() => remover(vinculo)}
                        disabled={removendo !== null}
                      >
                        Remover
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {ehPesquisadora && (
        <AdicionarVinculo
          usuarioId={id}
          jaVinculados={new Set((vinculos.dados ?? []).map((v) => v.estudoId))}
          aoAdicionar={() => {
            setMensagem(null)
            vinculos.recarregar()
          }}
        />
      )}
      {conta.dados && !ehPesquisadora && (
        <p>
          Só contas de perfil pesquisador recebem vínculos aqui. O vínculo de participante é feito pela coordenação,
          na ficha do participante.
        </p>
      )}
    </>
  )
}

type AdicionarVinculoProps = {
  usuarioId: string
  jaVinculados: Set<string>
  aoAdicionar: () => void
}

function AdicionarVinculo({ usuarioId, jaVinculados, aoAdicionar }: AdicionarVinculoProps) {
  const estudos = useCarregamento(carregarEstudosDisponiveis)
  const [estudoId, setEstudoId] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [erroCampo, setErroCampo] = useState<string | null>(null)
  const [erroGeral, setErroGeral] = useState<string | null>(null)
  const opcoes = (estudos.dados ?? []).filter((estudo) => !jaVinculados.has(estudo.id))

  async function adicionar(evento: FormEvent) {
    evento.preventDefault()
    if (!estudoId) {
      setErroCampo('Escolha o estudo')
      return
    }
    setEnviando(true)
    setErroCampo(null)
    setErroGeral(null)
    try {
      await vinculosApi.criar(usuarioId, estudoId)
      setEstudoId('')
      aoAdicionar()
    } catch (falha) {
      const erro = interpretarErroDeVinculo(falha)
      setErroCampo(erro.estudo)
      setErroGeral(erro.geral)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form className="formulario" onSubmit={adicionar} aria-labelledby="titulo-adicionar-vinculo" noValidate>
      <h2 id="titulo-adicionar-vinculo">Adicionar como pesquisador</h2>
      {erroGeral && (
        <p className="alerta alerta--erro" role="alert">
          {erroGeral}
        </p>
      )}
      {estudos.erro && (
        <p className="alerta alerta--erro" role="alert">
          {estudos.erro}
        </p>
      )}
      <Campo rotulo="Estudo" erro={erroCampo ?? undefined}>
        <select value={estudoId} onChange={(e) => setEstudoId(e.target.value)} disabled={estudos.carregando}>
          <option value="">{estudos.carregando ? 'Carregando estudos…' : 'Selecione o estudo'}</option>
          {opcoes.map((estudo) => (
            <option key={estudo.id} value={estudo.id}>
              {estudo.titulo}
            </option>
          ))}
        </select>
      </Campo>
      <button type="submit" className="botao" disabled={enviando}>
        {enviando ? 'Adicionando…' : 'Adicionar vínculo'}
      </button>
    </form>
  )
}
