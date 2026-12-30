package UEPB.ESWII.ClinicalStudyPB;

import static org.assertj.core.api.Assertions.assertThat;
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
            var antes = banco.contagens();
            banco.executar("db/demo/R__demo_34_duracao_conflito.sql", 2);
            assertThat(banco.contagens()).isEqualTo(antes);
        }
    }
}
