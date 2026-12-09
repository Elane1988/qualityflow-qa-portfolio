package br.com.qualityflow.support;

import br.com.qualityflow.config.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao MySQL da loja (camada SQL do plano de testes).
 *
 * <p>Usado para confirmar o que a tela e a API não mostram (conta gravada, papel do usuário,
 * hash da senha) e para preparar estados difíceis de obter pela interface, como uma
 * solicitação de redefinição de senha com mais de 24 horas, sem precisar esperar.</p>
 *
 * <p>Todas as consultas usam {@link PreparedStatement} com parâmetros: os valores nunca são
 * concatenados no SQL. As mesmas consultas estão em {@code sql/v1-conta-do-cliente.sql}.</p>
 */
public final class BancoDeDados {

    /** Uma linha de {@code wp_users}, com o papel gravado em {@code wp_usermeta}. */
    public record ContaNoBanco(long id, String login, String email, String papel, String hashDaSenha) {
    }

    private static final String CONSULTA_DE_CONTAS = """
            SELECT u.ID, u.user_login, u.user_email, u.user_pass, m.meta_value AS papel
            FROM wp_users u
            LEFT JOIN wp_usermeta m ON m.user_id = u.ID AND m.meta_key = 'wp_capabilities'
            WHERE u.%s = ?
            """;

    private BancoDeDados() {
    }

    /** Contas gravadas com o e-mail informado (TC-003, TC-005, TC-006, TC-008, TC-020). */
    public static List<ContaNoBanco> contasComEmail(String email) {
        return contas("user_email", email);
    }

    /** Contas gravadas com o nome de usuário informado. */
    public static List<ContaNoBanco> contasComLogin(String login) {
        return contas("user_login", login);
    }

    /** Hash da senha do cliente; falha se não houver exatamente uma conta com o e-mail. */
    public static String hashDaSenha(String email) {
        List<ContaNoBanco> contas = contasComEmail(email);
        if (contas.size() != 1) {
            throw new IllegalStateException("Esperava 1 conta com " + email + ", encontrei " + contas.size());
        }
        return contas.get(0).hashDaSenha();
    }

    /**
     * "Envelhece" a solicitação de redefinição de senha do cliente. A chave fica em
     * {@code wp_users.user_activation_key} no formato {@code horário:hash}: só o horário muda.
     *
     * @return quantidade de linhas alteradas (1 se o cliente tem uma solicitação aberta)
     */
    public static int envelhecerSolicitacaoDeRedefinicao(String email, long segundos) {
        String sql = """
                UPDATE wp_users
                SET user_activation_key = CONCAT(
                      UNIX_TIMESTAMP() - ?,
                      SUBSTRING(user_activation_key, LOCATE(':', user_activation_key)))
                WHERE user_email = ? AND LOCATE(':', user_activation_key) > 0
                """;
        try (Connection conexao = conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, segundos);
            comando.setString(2, email);
            return comando.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao alterar a solicitação de redefinição de " + email, e);
        }
    }

    /** {@code coluna} vem só dos métodos acima (valor fixo); o valor buscado vai como parâmetro. */
    private static List<ContaNoBanco> contas(String coluna, String valor) {
        try (Connection conexao = conectar();
             PreparedStatement consulta = conexao.prepareStatement(CONSULTA_DE_CONTAS.formatted(coluna))) {
            consulta.setString(1, valor);
            try (ResultSet linhas = consulta.executeQuery()) {
                List<ContaNoBanco> contas = new ArrayList<>();
                while (linhas.next()) {
                    contas.add(new ContaNoBanco(
                            linhas.getLong("ID"),
                            linhas.getString("user_login"),
                            linhas.getString("user_email"),
                            linhas.getString("papel"),
                            linhas.getString("user_pass")));
                }
                return contas;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao consultar contas por " + coluna, e);
        }
    }

    private static Connection conectar() throws SQLException {
        return DriverManager.getConnection(Config.urlDoBanco(), Config.usuarioDoBanco(), Config.senhaDoBanco());
    }
}
