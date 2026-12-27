package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoRequest;
import UEPB.ESWII.ClinicalStudyPB.controller.dto.VinculoResponse;
import UEPB.ESWII.ClinicalStudyPB.domain.enums.PapelVinculo;
import UEPB.ESWII.ClinicalStudyPB.service.ConflitoRegraException;
import UEPB.ESWII.ClinicalStudyPB.service.RecursoNaoEncontradoException;
import UEPB.ESWII.ClinicalStudyPB.service.VinculoContaService;
import UEPB.ESWII.ClinicalStudyPB.service.VinculoEstudoService;
import UEPB.ESWII.ClinicalStudyPB.support.CenarioRecrutamento;
import UEPB.ESWII.ClinicalStudyPB.support.DisparoSimultaneo;

/**
 * T174 (RQ-T174-02 a 05): regras do vínculo por estudo com o banco real, cada código de erro e o caminho feliz. Sem
 * {@code @Transactional}: a remoção simultânea dos dois últimos pesquisadores usa transações reais
 * ({@link DisparoSimultaneo}), e o cenário apaga o que criou no {@code @AfterEach}.
 */
@SpringBootTest
class VinculoEstudoServiceTest {

    @Autowired
    private VinculoEstudoService service;
    @Autowired
    private VinculoContaService vinculoContaService;
    @Autowired
    private JdbcTemplate jdbc;

    private final List<UUID> estudos = new ArrayList<>();
    private final List<UUID> contas = new ArrayList<>();

    @AfterEach
    void limpar() {
        for (UUID estudo : estudos) {
            String id = estudo.toString();
            jdbc.update("DELETE FROM vinculos_estudo WHERE estudo_id = CAST(? AS UUID)", id);
            jdbc.update("DELETE FROM participacoes WHERE estudo_id = CAST(? AS UUID)", id);
            jdbc.update("DELETE FROM candidatos WHERE estudo_id = CAST(? AS UUID)", id);
            jdbc.update("DELETE FROM estudos WHERE id = CAST(? AS UUID)", id);
        }
        for (UUID conta : contas) {
            jdbc.update("DELETE FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID)", conta.toString());
            jdbc.update("DELETE FROM usuarios WHERE id = CAST(? AS UUID)", conta.toString());
        }
    }

    // ---- cenário, direto no banco ----

    private UUID conta(String perfil, boolean ativa) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO usuarios (id, nome, email, senha, perfil, ativo) VALUES (CAST(? AS UUID), ?, ?, 'x', ?, ?)",
                id.toString(), "Conta T174 " + perfil + " " + id.toString().substring(0, 8),
                "t174." + id + "@clinicalstudy.test", perfil, ativa);
        contas.add(id);
        return id;
    }

    /** Estudo com o responsável seed e o vínculo PESQUISADOR dele. */
    private UUID estudo() {
        UUID estudo = UUID.randomUUID();
        jdbc.update("INSERT INTO estudos (id, titulo, objetivo, responsavel_id, data_inicio, data_fim, "
                + "limite_participantes, status) SELECT CAST(? AS UUID), 'Estudo T174', 'Objetivo.', id, "
                + "DATE '2026-11-01', DATE '2027-05-01', 6, 'RECRUTAMENTO' FROM usuarios "
                + "WHERE email = 'pesquisador@clinicalstudy.test'", estudo.toString());
        CenarioRecrutamento.comVinculoDoResponsavel(jdbc, estudo);
        estudos.add(estudo);
        return estudo;
    }

    private UUID responsavel() {
        return jdbc.queryForObject("SELECT id FROM usuarios WHERE email = 'pesquisador@clinicalstudy.test'", UUID.class);
    }

    private UUID vinculoDe(UUID conta, UUID estudo) {
        return jdbc.queryForObject("SELECT id FROM vinculos_estudo WHERE usuario_id = CAST(? AS UUID) "
                + "AND estudo_id = CAST(? AS UUID)", UUID.class, conta.toString(), estudo.toString());
    }

    private int pesquisadoresDo(UUID estudo) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM vinculos_estudo WHERE estudo_id = CAST(? AS UUID) "
                + "AND papel = 'PESQUISADOR'", Integer.class, estudo.toString());
    }

    private UUID participacao(UUID estudo, String codigo) {
        UUID candidato = UUID.randomUUID();
        UUID participacao = UUID.randomUUID();
        jdbc.update("INSERT INTO candidatos (id, estudo_id, codigo, nome_ficticio, data_nascimento, situacao) "
                + "VALUES (CAST(? AS UUID), CAST(? AS UUID), ?, ?, DATE '1990-01-01', 'INCLUIDO')",
                candidato.toString(), estudo.toString(), codigo, "Pessoa " + codigo + " (Ficticia)");
        jdbc.update("INSERT INTO participacoes (id, candidato_id, estudo_id, data_inclusao, incluido_por_id) "
                + "SELECT CAST(? AS UUID), CAST(? AS UUID), CAST(? AS UUID), CURRENT_DATE, id FROM usuarios "
                + "WHERE email = 'coordenador@clinicalstudy.test'",
                participacao.toString(), candidato.toString(), estudo.toString());
        return participacao;
    }

    private static void esperaConflito(Runnable chamada, String codigo) {
        assertThatThrownBy(chamada::run).isInstanceOf(ConflitoRegraException.class).extracting("codigo")
                .isEqualTo(codigo);
    }

    // ---- criar ----

    @Test
    @DisplayName("RQ-T174-02: cria o vínculo PESQUISADOR com autor e data; aparece nas listas da conta e do estudo")
    void criaVinculoDePesquisador() {
        UUID estudo = estudo();
        UUID pesquisadora = conta("PESQUISADOR", true);
        UUID admin = jdbc.queryForObject("SELECT id FROM usuarios WHERE email = 'admin@clinicalstudy.test'", UUID.class);

        VinculoResponse criado = service.criar(pesquisadora, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), admin);

        assertThat(criado.papel()).isEqualTo(PapelVinculo.PESQUISADOR);
        assertThat(criado.estudoId()).isEqualTo(estudo);
        assertThat(criado.criadoPorNome()).isNotBlank();
        assertThat(criado.criadoEm()).isNotNull();
        assertThat(service.daConta(pesquisadora)).extracting(VinculoResponse::id).containsExactly(criado.id());
        assertThat(service.doEstudo(estudo)).extracting(VinculoResponse::usuarioId).contains(pesquisadora, responsavel());
    }

    @Test
    @DisplayName("404: conta ou estudo inexistente")
    void contaOuEstudoInexistente() {
        UUID estudo = estudo();
        UUID pesquisadora = conta("PESQUISADOR", true);

        assertThatThrownBy(() -> service.criar(UUID.randomUUID(), new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.criar(pesquisadora,
                new VinculoRequest(UUID.randomUUID(), PapelVinculo.PESQUISADOR), null))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.daConta(UUID.randomUUID())).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.doEstudo(UUID.randomUUID())).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    @DisplayName("409 PAPEL_NAO_GERENCIAVEL: o administrador não cria vínculo PARTICIPANTE")
    void papelParticipanteNaoGerenciavel() {
        UUID estudo = estudo();
        UUID participante = conta("PARTICIPANTE", true);

        esperaConflito(() -> service.criar(participante, new VinculoRequest(estudo, PapelVinculo.PARTICIPANTE), null),
                VinculoEstudoService.PAPEL_NAO_GERENCIAVEL);
    }

    @Test
    @DisplayName("409 PERFIL_INCOMPATIVEL_COM_O_PAPEL: conta que não é PESQUISADOR (coordenador, participante, admin)")
    void perfilIncompativel() {
        UUID estudo = estudo();
        for (String perfil : List.of("COORDENADOR", "PARTICIPANTE", "ADMINISTRADOR")) {
            UUID conta = conta(perfil, true);
            esperaConflito(() -> service.criar(conta, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null),
                    VinculoEstudoService.PERFIL_INCOMPATIVEL_COM_O_PAPEL);
        }
    }

    @Test
    @DisplayName("409 CONTA_INATIVA: conta pesquisadora desativada")
    void contaInativa() {
        UUID estudo = estudo();
        UUID inativa = conta("PESQUISADOR", false);

        esperaConflito(() -> service.criar(inativa, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null),
                VinculoEstudoService.CONTA_INATIVA);
    }

    @Test
    @DisplayName("409 VINCULO_DUPLICADO: a conta já é pesquisadora do estudo")
    void vinculoDuplicado() {
        UUID estudo = estudo();

        esperaConflito(() -> service.criar(responsavel(), new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null),
                VinculoEstudoService.VINCULO_DUPLICADO);
    }

    @Test
    @DisplayName("409 PAPEL_CONFLITANTE_NO_ESTUDO: a conta pesquisadora já é participante do estudo")
    void papelConflitante() {
        UUID estudo = estudo();
        UUID doisPapeis = conta("PESQUISADOR", true);
        vinculoContaService.vincular(participacao(estudo, "T174-01"), doisPapeis);

        esperaConflito(() -> service.criar(doisPapeis, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null),
                VinculoEstudoService.PAPEL_CONFLITANTE_NO_ESTUDO);
    }

    @Test
    @DisplayName("Ordem: PAPEL_NAO_GERENCIAVEL antes do perfil, perfil antes de conta inativa")
    void ordemDasVerificacoes() {
        UUID estudo = estudo();
        UUID coordenadorInativo = conta("COORDENADOR", false);

        esperaConflito(() -> service.criar(coordenadorInativo, new VinculoRequest(estudo, PapelVinculo.PARTICIPANTE),
                null), VinculoEstudoService.PAPEL_NAO_GERENCIAVEL);
        esperaConflito(() -> service.criar(coordenadorInativo, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR),
                null), VinculoEstudoService.PERFIL_INCOMPATIVEL_COM_O_PAPEL);
    }

    // ---- remover ----

    @Test
    @DisplayName("RQ-T174-03: remove o vínculo PESQUISADOR quando o estudo tem outro")
    void removeVinculo() {
        UUID estudo = estudo();
        UUID pesquisadora = conta("PESQUISADOR", true);
        VinculoResponse criado = service.criar(pesquisadora, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null);

        service.remover(criado.id());

        assertThat(pesquisadoresDo(estudo)).isEqualTo(1);
        assertThatThrownBy(() -> service.remover(criado.id())).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    @DisplayName("409 ULTIMO_PESQUISADOR_DO_ESTUDO: não remove o único pesquisador")
    void naoRemoveOUltimo() {
        UUID estudo = estudo();

        esperaConflito(() -> service.remover(vinculoDe(responsavel(), estudo)),
                VinculoEstudoService.ULTIMO_PESQUISADOR_DO_ESTUDO);
        assertThat(pesquisadoresDo(estudo)).isEqualTo(1);
    }

    @Test
    @DisplayName("409 PAPEL_NAO_GERENCIAVEL: o vínculo PARTICIPANTE não é removido por aqui")
    void naoRemoveVinculoDeParticipante() {
        UUID estudo = estudo();
        UUID participante = conta("PARTICIPANTE", true);
        vinculoContaService.vincular(participacao(estudo, "T174-02"), participante);

        esperaConflito(() -> service.remover(vinculoDe(participante, estudo)), VinculoEstudoService.PAPEL_NAO_GERENCIAVEL);
    }

    @Test
    @DisplayName("Concorrência: duas remoções simultâneas dos dois últimos pesquisadores dão um sucesso e um 409")
    void remocaoSimultaneaDosDoisUltimos() throws Exception {
        for (int rodada = 0; rodada < 3; rodada++) {
            UUID estudo = estudo();
            UUID outra = conta("PESQUISADOR", true);
            service.criar(outra, new VinculoRequest(estudo, PapelVinculo.PESQUISADOR), null);
            List<UUID> vinculos = List.of(vinculoDe(responsavel(), estudo), vinculoDe(outra, estudo));

            List<String> resultados = DisparoSimultaneo.juntas(2, i -> () -> {
                try {
                    service.remover(vinculos.get(i));
                    return "OK";
                } catch (ConflitoRegraException erro) {
                    return erro.getCodigo();
                }
            });

            assertThat(resultados).as("rodada " + rodada)
                    .containsExactlyInAnyOrder("OK", VinculoEstudoService.ULTIMO_PESQUISADOR_DO_ESTUDO);
            assertThat(pesquisadoresDo(estudo)).as("o estudo nunca fica sem pesquisador").isEqualTo(1);
        }
    }

    // ---- vínculo da conta ao participante (RQ-T174-04 e 05) ----

    @Test
    @DisplayName("RQ-T174-04: o coordenador liga a conta de dois papéis e o vínculo PARTICIPANTE nasce junto")
    void contaDeDoisPapeis() {
        UUID estudoA = estudo();
        UUID estudoB = estudo();
        UUID doisPapeis = conta("PESQUISADOR", true);
        service.criar(doisPapeis, new VinculoRequest(estudoA, PapelVinculo.PESQUISADOR), null);

        vinculoContaService.vincular(participacao(estudoB, "T174-03"), doisPapeis);

        assertThat(service.daConta(doisPapeis)).extracting(VinculoResponse::estudoId, VinculoResponse::papel)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(estudoA, PapelVinculo.PESQUISADOR),
                        org.assertj.core.groups.Tuple.tuple(estudoB, PapelVinculo.PARTICIPANTE));
        // na ficha do estudo B o e-mail do participante não aparece (RQ-T174-09)
        assertThat(service.doEstudo(estudoB)).filteredOn(v -> v.papel() == PapelVinculo.PARTICIPANTE)
                .singleElement().extracting(VinculoResponse::usuarioEmail).isNull();
    }

    @Test
    @DisplayName("RQ-T174-04: conta pesquisadora do mesmo estudo é recusada; e a mesma conta participa de dois estudos")
    void contaPesquisadoraDoMesmoEstudo() {
        UUID estudo = estudo();
        UUID outroEstudo = estudo();
        UUID participante = conta("PARTICIPANTE", true);

        esperaConflito(() -> vinculoContaService.vincular(participacao(estudo, "T174-04"), responsavel()),
                VinculoEstudoService.PAPEL_CONFLITANTE_NO_ESTUDO);
        vinculoContaService.vincular(participacao(estudo, "T174-05"), participante);
        vinculoContaService.vincular(participacao(outroEstudo, "T174-06"), participante);
        esperaConflito(() -> vinculoContaService.vincular(participacao(estudo, "T174-07"), participante),
                VinculoContaService.CONTA_JA_VINCULADA);
        assertThat(service.daConta(participante)).hasSize(2);
    }

    @Test
    @DisplayName("RQ-T174-05: contas disponíveis para a participação excluem quem já tem vínculo no estudo")
    void contasDisponiveisDoEstudo() {
        UUID estudo = estudo();
        UUID livrePesquisadora = conta("PESQUISADOR", true);
        UUID livreParticipante = conta("PARTICIPANTE", true);
        UUID inativa = conta("PARTICIPANTE", false);
        UUID coordenador = conta("COORDENADOR", true);
        UUID jaNoEstudo = conta("PARTICIPANTE", true);
        vinculoContaService.vincular(participacao(estudo, "T174-08"), jaNoEstudo);
        UUID participacao = participacao(estudo, "T174-09");

        List<UUID> ids = vinculoContaService.contasDisponiveis(participacao).stream()
                .map(c -> c.usuarioId()).toList();

        assertThat(ids).contains(livrePesquisadora, livreParticipante)
                .doesNotContain(inativa, coordenador, jaNoEstudo, responsavel());
    }
}
