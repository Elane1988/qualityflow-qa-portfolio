package br.com.qualityflow.support;

import br.com.qualityflow.config.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Acesso ao MySQL da loja (camada SQL do plano de testes).
 *
 * <p>Usado para preparar estados difíceis de obter pela interface, como uma solicitação de
 * redefinição de senha com mais de 24 horas, sem precisar esperar.</p>
 */
public final class BancoDeDados {

    private BancoDeDados() {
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

    private static Connection conectar() throws SQLException {
        return DriverManager.getConnection(Config.urlDoBanco(), Config.usuarioDoBanco(), Config.senhaDoBanco());
    }
}
