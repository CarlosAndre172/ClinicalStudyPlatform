import { Link } from 'react-router'

// RF31 (T175): a mensagem muda quando a conta não tem papel de leitura no estudo aberto
export function AcessoNegadoPage({ mensagem }: { mensagem?: string }) {
  return (
    <>
      <h1>Acesso negado</h1>
      <p>{mensagem ?? 'Seu perfil não tem permissão para acessar esta página.'}</p>
      <Link to="/inicio">Voltar para o início</Link>
    </>
  )
}
