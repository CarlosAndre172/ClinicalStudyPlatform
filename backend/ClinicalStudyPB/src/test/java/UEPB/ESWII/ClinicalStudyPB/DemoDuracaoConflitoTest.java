package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.time.LocalDateTime;

import UEPB.ESWII.ClinicalStudyPB.support.BancoDemo;
import org.junit.jupiter.api.Test;

class DemoDuracaoConflitoTest {
    @Test
    void cargaRf23EhRepetivel() throws Exception {
        try (BancoDemo banco = BancoDemo.migrado()) {
            var jdbc = banco.jdbc();
            String estudo = "cast('d8500000-0000-4000-8000-000000003401' as uuid)";
            assertThat(jdbc.queryForList("select duracao_minutos from visitas_planejadas where estudo_id = " + estudo, Integer.class))
                    .containsExactlyInAnyOrder(30, 60);
            assertThat(jdbc.queryForObject("select count(*) from participacoes where estudo_id = " + estudo, Integer.class)).isEqualTo(3);
            assertThat(jdbc.queryForList("select va.situacao from visitas_agendadas va join participacoes p on p.id = va.participacao_id where p.estudo_id = " + estudo, String.class))
                    .containsExactlyInAnyOrder("AGENDADA", "CANCELADA");
            assertThat(jdbc.queryForObject("select count(*) from candidatos c join usuarios u on u.id = c.usuario_id where u.email = 'demo.doispapeis@clinicalstudy.test'", Integer.class)).isEqualTo(2);
            var conflito = jdbc.queryForObject("""
                    select va.data_hora_agendada, vp.duracao_minutos, va.situacao, p.data_inclusao
                    from visitas_agendadas va
                    join visitas_planejadas vp on vp.id = va.visita_planejada_id
                    join participacoes p on p.id = va.participacao_id
                    join candidatos c on c.id = p.candidato_id
                    join usuarios u on u.id = c.usuario_id
                    where va.id = cast('d8500000-0000-4000-8000-000000003423' as uuid)
                      and p.estudo_id = cast(? as uuid)
                      and vp.estudo_id = p.estudo_id
                      and u.email = ?
                    """, (rs, row) -> {
                        assertThat(rs.getInt("duracao_minutos")).isEqualTo(30);
                        assertThat(rs.getString("situacao")).isEqualTo("AGENDADA");
                        var inicio = rs.getObject("data_hora_agendada", LocalDateTime.class);
                        assertThat(inicio.toLocalTime()).isEqualTo(java.time.LocalTime.of(10, 30));
                        var inclusao = rs.getObject("data_inclusao", LocalDate.class);
                        assertThat(inicio.toLocalDate()).isBetween(inclusao.plusDays(4), inclusao.plusDays(8));
                        return inicio;
                    }, BancoDemo.ESTUDO_PAPEIS_B, BancoDemo.CONTA_DOIS_PAPEIS);
            var inclusaoRf23 = jdbc.queryForObject("""
                    select p.data_inclusao from participacoes p
                    join candidatos c on c.id = p.candidato_id
                    join usuarios u on u.id = c.usuario_id
                    where p.estudo_id = cast(? as uuid) and u.email = ?
                    """, LocalDate.class, "d8500000-0000-4000-8000-000000003401", BancoDemo.CONTA_DOIS_PAPEIS);
            assertThat(conflito.toLocalDate()).isBetween(inclusaoRf23.plusDays(3), inclusaoRf23.plusDays(7));
            var antes = banco.contagens();
            banco.executar("db/demo/R__demo_34_duracao_conflito.sql", 2);
            assertThat(banco.contagens()).isEqualTo(antes);
        }
    }
}
