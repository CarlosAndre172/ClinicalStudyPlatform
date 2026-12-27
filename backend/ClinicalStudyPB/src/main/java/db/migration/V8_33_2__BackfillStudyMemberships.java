package db.migration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * T171 (Sprint 5, PBI-33, RF31): preenche {@code vinculos_estudo} a partir dos dados existentes, sem que nenhuma
 * conta perca o acesso que tinha (convenções da Sprint 5, ajustes 1 e 3).
 *
 * <ol>
 *   <li>PARTICIPANTE: a conta de cada candidato com conta e participação, no estudo do candidato.</li>
 *   <li>PESQUISADOR: cada conta ativa de perfil PESQUISADOR em cada estudo (o responsável e os demais, porque até a
 *       Sprint 4 qualquer pesquisador lia e escrevia em qualquer estudo). O administrador remove o excesso depois.</li>
 * </ol>
 *
 * <p>Se uma conta cair nos dois papéis no mesmo estudo, fica o PARTICIPANTE e sai um aviso no log (RQ-T171-09).
 * Idempotente: só insere o par (conta, estudo) que ainda não tem vínculo, então rodar de novo não duplica nem falha.
 * Os ids são gerados em Java ({@link UUID#randomUUID()}), porque não há função de UUID comum ao H2 e ao PostgreSQL.</p>
 */
public class V8_33_2__BackfillStudyMemberships extends BaseJavaMigration {

    private static final Logger LOG = LoggerFactory.getLogger(V8_33_2__BackfillStudyMemberships.class);

    @Override
    public void migrate(Context context) throws Exception {
        preencher(context.getConnection());
    }

    /** Resultado do preenchimento, para os testes e o log. */
    public record Resultado(int participantes, int pesquisadores, int conflitos) {
    }

    /** Executa o preenchimento na conexão (público para o teste chamar de novo e conferir a idempotência). */
    public static Resultado preencher(Connection conexao) throws SQLException {
        Map<String, String> existentes = new HashMap<>();
        try (PreparedStatement st = conexao.prepareStatement("SELECT usuario_id, estudo_id, papel FROM vinculos_estudo");
                ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                existentes.put(chave(rs.getObject(1, UUID.class), rs.getObject(2, UUID.class)), rs.getString(3));
            }
        }

        // 1. participantes primeiro: no conflito, o PARTICIPANTE é o que fica
        Map<String, UUID[]> participantes = new LinkedHashMap<>();
        try (PreparedStatement st = conexao.prepareStatement("SELECT DISTINCT c.usuario_id, c.estudo_id FROM candidatos c "
                + "JOIN participacoes p ON p.candidato_id = c.id WHERE c.usuario_id IS NOT NULL ORDER BY c.estudo_id, c.usuario_id");
                ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                UUID usuario = rs.getObject(1, UUID.class);
                UUID estudo = rs.getObject(2, UUID.class);
                participantes.put(chave(usuario, estudo), new UUID[] { usuario, estudo });
            }
        }

        Timestamp agora = Timestamp.valueOf(LocalDateTime.now());
        int novosParticipantes = 0;
        int novosPesquisadores = 0;
        int conflitos = 0;
        try (PreparedStatement insert = conexao.prepareStatement("INSERT INTO vinculos_estudo "
                + "(id, usuario_id, estudo_id, papel, criado_por_id, criado_em) VALUES (?, ?, ?, ?, NULL, ?)")) {
            for (Map.Entry<String, UUID[]> par : participantes.entrySet()) {
                if (!existentes.containsKey(par.getKey())) {
                    inserir(insert, par.getValue()[0], par.getValue()[1], "PARTICIPANTE", agora);
                    existentes.put(par.getKey(), "PARTICIPANTE");
                    novosParticipantes++;
                }
            }

            // 2. toda conta ativa de perfil PESQUISADOR em todo estudo
            try (PreparedStatement st = conexao.prepareStatement("SELECT u.id, e.id FROM usuarios u CROSS JOIN estudos e "
                    + "WHERE u.perfil = 'PESQUISADOR' AND u.ativo = TRUE ORDER BY e.id, u.id");
                    ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    UUID usuario = rs.getObject(1, UUID.class);
                    UUID estudo = rs.getObject(2, UUID.class);
                    String chave = chave(usuario, estudo);
                    String papelAtual = existentes.get(chave);
                    if (papelAtual == null) {
                        inserir(insert, usuario, estudo, "PESQUISADOR", agora);
                        existentes.put(chave, "PESQUISADOR");
                        novosPesquisadores++;
                    } else if ("PARTICIPANTE".equals(papelAtual)) {
                        conflitos++;
                        LOG.warn("RF31 (V8_33_2): a conta {} é pesquisadora e participante do estudo {}; fica o vínculo "
                                + "PARTICIPANTE e o administrador revisa o de pesquisador", usuario, estudo);
                    }
                }
            }
        }
        LOG.info("RF31 (V8_33_2): {} vínculos PARTICIPANTE e {} PESQUISADOR criados; {} contas com os dois papéis no "
                + "mesmo estudo ficaram como PARTICIPANTE", novosParticipantes, novosPesquisadores, conflitos);
        return new Resultado(novosParticipantes, novosPesquisadores, conflitos);
    }

    private static void inserir(PreparedStatement insert, UUID usuario, UUID estudo, String papel, Timestamp agora)
            throws SQLException {
        insert.setObject(1, UUID.randomUUID());
        insert.setObject(2, usuario);
        insert.setObject(3, estudo);
        insert.setString(4, papel);
        insert.setTimestamp(5, agora);
        insert.executeUpdate();
    }

    private static String chave(UUID usuario, UUID estudo) {
        return usuario + "/" + estudo;
    }
}
