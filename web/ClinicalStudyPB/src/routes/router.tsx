import { createBrowserRouter, Navigate, type RouteObject } from 'react-router'
import { AppLayout } from '../components/layout/AppLayout'
import { PublicLayout } from '../components/layout/PublicLayout'
import { AbaAgenda } from '../pages/estudos/detalhe/acompanhamento/AbaAgenda'
import { AgendamentoParticipantePage } from '../pages/estudos/detalhe/acompanhamento/AgendamentoParticipantePage'
import { VisitaAgendadaPage } from '../pages/estudos/detalhe/acompanhamento/VisitaAgendadaPage'
import { AbaCandidatos } from '../pages/estudos/detalhe/abas/AbaCandidatos'
import { AbaCriterios } from '../pages/estudos/detalhe/abas/AbaCriterios'
import { AbaParticipantes } from '../pages/estudos/detalhe/abas/AbaParticipantes'
import { AbaResumo } from '../pages/estudos/detalhe/abas/AbaResumo'
import { AbaVisitas } from '../pages/estudos/detalhe/abas/AbaVisitas'
import { FichaParticipantePage } from '../pages/estudos/detalhe/acompanhamento/FichaParticipantePage'
import { FichaCandidatoPage } from '../pages/estudos/detalhe/candidato/FichaCandidatoPage'
import { RelatorioPage } from '../pages/estudos/detalhe/relatorio/RelatorioPage'
import { AbaSolicitacoes } from '../pages/estudos/detalhe/solicitacoes/AbaSolicitacoes'
import { EstudoDetalhePage } from '../pages/estudos/detalhe/EstudoDetalhePage'
import { EstudoFormPage } from '../pages/estudos/EstudoFormPage'
import { EstudosPage } from '../pages/estudos/EstudosPage'
import { InicioPage } from '../pages/InicioPage'
import { LoginPage } from '../pages/LoginPage'
import { NaoEncontradoPage } from '../pages/NaoEncontradoPage'
import { UsuarioFormPage } from '../pages/usuarios/UsuarioFormPage'
import { UsuariosPage } from '../pages/usuarios/UsuariosPage'
import { VinculosDoUsuario } from '../pages/usuarios/VinculosDoUsuario'
import { perfisDaRota } from './navegacao'
import { RequerAutenticacao, RequerPapelNaAba, RequerPerfil } from './RotaProtegida'

// Exportadas para os testes montarem a mesma árvore com createMemoryRouter
export const rotas: RouteObject[] = [
  {
    element: <PublicLayout />,
    children: [{ path: '/login', element: <LoginPage /> }],
  },
  {
    path: '/',
    element: (
      <RequerAutenticacao>
        <AppLayout />
      </RequerAutenticacao>
    ),
    children: [
      { index: true, element: <Navigate to="/inicio" replace /> },
      { path: 'inicio', element: <InicioPage /> },
      {
        path: 'usuarios',
        element: <RequerPerfil perfis={perfisDaRota('/usuarios')} />,
        children: [
          { index: true, element: <UsuariosPage /> },
          { path: 'novo', element: <UsuarioFormPage /> },
          { path: ':id', element: <UsuarioFormPage /> },
          { path: ':id/vinculos', element: <VinculosDoUsuario /> },
        ],
      },
      {
        path: 'estudos',
        element: <RequerPerfil perfis={perfisDaRota('/estudos')} />,
        children: [
          { index: true, element: <EstudosPage /> },
          // Cadastro e edição só para o pesquisador (matriz RBAC, RF04)
          {
            element: <RequerPerfil perfis={['PESQUISADOR']} />,
            children: [
              { path: 'novo', element: <EstudoFormPage /> },
              { path: ':estudoId/editar', element: <EstudoFormPage /> },
            ],
          },
          // Detalhe do estudo com abas como rotas aninhadas (T39); cada aba tem guard por perfil
          {
            path: ':estudoId',
            element: <EstudoDetalhePage />,
            children: [
              { index: true, element: <Navigate to="resumo" replace /> },
              {
                path: 'resumo',
                element: (
                  <RequerPapelNaAba aba="resumo">
                    <AbaResumo />
                  </RequerPapelNaAba>
                ),
              },
              {
                path: 'criterios',
                element: (
                  <RequerPapelNaAba aba="criterios">
                    <AbaCriterios />
                  </RequerPapelNaAba>
                ),
              },
              {
                path: 'visitas',
                element: (
                  <RequerPapelNaAba aba="visitas">
                    <AbaVisitas />
                  </RequerPapelNaAba>
                ),
              },
              {
                path: 'candidatos',
                element: (
                  <RequerPapelNaAba aba="candidatos">
                    <AbaCandidatos />
                  </RequerPapelNaAba>
                ),
              },
              // Ficha do candidato (T52); recebe as seções de avaliação, consentimento e inclusão
              {
                path: 'candidatos/:candidatoId',
                element: (
                  <RequerPapelNaAba aba="candidatos">
                    <FichaCandidatoPage />
                  </RequerPapelNaAba>
                ),
              },
              {
                path: 'participantes',
                element: (
                  <RequerPapelNaAba aba="participantes">
                    <AbaParticipantes />
                  </RequerPapelNaAba>
                ),
              },
              // Agendamento de visitas (RF12, T77): agenda do estudo, ficha de agendamento e tela da visita.
              // Leitura para pesquisador e coordenador; os botões de escrita só aparecem ao coordenador.
              {
                path: 'agenda',
                element: (
                  <RequerPapelNaAba aba="agenda">
                    <AbaAgenda />
                  </RequerPapelNaAba>
                ),
              },
              // Solicitações do participante (RF19/RF20, T132): coordenador atende/recusa; pesquisador só consulta
              {
                path: 'solicitacoes',
                element: (
                  <RequerPapelNaAba aba="solicitacoes">
                    <AbaSolicitacoes />
                  </RequerPapelNaAba>
                ),
              },
              // Relatório de recrutamento e acompanhamento (RF22, T154): aberto pelo botão do painel, sem aba própria;
              // leitura para pesquisador e coordenador
              {
                path: 'relatorio',
                element: (
                  <RequerPerfil perfis={['PESQUISADOR', 'COORDENADOR']}>
                    <RelatorioPage />
                  </RequerPerfil>
                ),
              },
              {
                path: 'participantes/:participacaoId/agendamento',
                element: (
                  <RequerPapelNaAba aba="participantes">
                    <AgendamentoParticipantePage />
                  </RequerPapelNaAba>
                ),
              },
              {
                path: 'participantes/:participacaoId/visitas/:visitaAgendadaId',
                element: (
                  <RequerPapelNaAba aba="participantes">
                    <VisitaAgendadaPage />
                  </RequerPapelNaAba>
                ),
              },
              // Ficha do participante com o histórico (T97, RF15): pesquisador e coordenador, somente leitura
              {
                path: 'participantes/:participacaoId',
                element: (
                  <RequerPapelNaAba aba="participantes">
                    <FichaParticipantePage />
                  </RequerPapelNaAba>
                ),
              },
            ],
          },
        ],
      },
      { path: '*', element: <NaoEncontradoPage /> },
    ],
  },
]

export const router = createBrowserRouter(rotas)
