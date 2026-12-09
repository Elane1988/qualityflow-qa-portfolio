package br.com.qualityflow.sql;

import br.com.qualityflow.support.BancoDeDados;
import br.com.qualityflow.support.BancoDeDados.ContaNoBanco;
import br.com.qualityflow.support.LojaForm;
import br.com.qualityflow.support.Mailpit;
import br.com.qualityflow.support.MassaDeTestes;
import br.com.qualityflow.support.WooApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static br.com.qualityflow.support.MassaDeTestes.EMAIL_EXISTENTE;
import static br.com.qualityflow.support.MassaDeTestes.SENHA_FORTE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camada SQL do plano de testes: confirma no MySQL o que a tela não mostra.
 *
 * <p>A ação é feita como o cliente faria (formulário enviado por HTTP); a verificação lê
 * {@code wp_users} e {@code wp_usermeta}. Consultas equivalentes, para execução manual, estão
 * em {@code sql/v1-conta-do-cliente.sql}.</p>
 */
@Tag("sql")
@DisplayName("V1 - Validação de dados da conta do cliente no banco (SQL)")
class ContaNoBancoSqlTest {

    private static final String NOVA_SENHA = "Qf#Nova-2026!forte";

    /** E-mails de contas criadas no teste, removidas ao final para não sujar a massa. */
    private final List<String> paraLimpar = new ArrayList<>();

    @AfterEach
    void limparContasCriadas() {
        paraLimpar.forEach(email -> WooApi.idsDeClientesComEmail(email).forEach(WooApi::excluirCliente));
    }

    @Test
    @Tag("TC-003")
    @DisplayName("TC-003 - Cadastro pela loja grava uma conta com o usuário escolhido e papel Cliente")
    void cadastroGravaContaComPapelCliente() {
        String usuario = "cliente." + MassaDeTestes.novo();
        String email = usuario + "@qualityflow.test";
        paraLimpar.add(email);

        Response resposta = new LojaForm().enviarCadastro(usuario, email, SENHA_FORTE);
        assertTrue(LojaForm.sessaoIniciada(resposta),
                "pré-condição: cadastro concluído; avisos: " + LojaForm.avisosDeErro(resposta));

        List<ContaNoBanco> contas = BancoDeDados.contasComEmail(email);
        assertEquals(1, contas.size(), "deve existir exatamente 1 conta com o e-mail");
        ContaNoBanco conta = contas.get(0);
        assertAll(
                () -> assertEquals(usuario, conta.login(), "user_login deve ser o nome escolhido pelo cliente"),
                () -> assertTrue(conta.papel() != null && conta.papel().contains("\"customer\""),
                        "papel deve ser customer; gravado: " + conta.papel()));
    }

    @Test
    @Tag("TC-005")
    @DisplayName("TC-005 - Cadastro pela loja com e-mail existente não cria segunda conta (RN-009)")
    void emailExistenteNaoDuplicaConta() {
        String usuario = "outro." + MassaDeTestes.novo();
        paraLimpar.add(usuario + "@qualityflow.test");

        Response resposta = new LojaForm().enviarCadastro(usuario, EMAIL_EXISTENTE, SENHA_FORTE);

        assertAll(
                () -> assertFalse(LojaForm.avisosDeErro(resposta).isEmpty(), "deve exibir mensagem de erro"),
                () -> assertFalse(LojaForm.sessaoIniciada(resposta), "não deve iniciar sessão"),
                () -> assertEquals(1, BancoDeDados.contasComEmail(EMAIL_EXISTENTE).size(),
                        "continua existindo uma única conta com o e-mail"),
                () -> assertEquals(List.of(), BancoDeDados.contasComLogin(usuario),
                        "não deve existir conta com o usuário da tentativa"));
    }

    @Test
    @Tag("TC-020")
    @DisplayName("TC-020 - Redefinição altera a senha no banco e a guarda como hash (RN-006)")
    void redefinicaoGravaNovoHash() {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste("reset", novo);
        paraLimpar.add(email);
        WooApi.criarCliente(email, "reset." + novo, SENHA_FORTE);
        String hashAntes = BancoDeDados.hashDaSenha(email);

        LojaForm visitante = new LojaForm();
        visitante.solicitarRedefinicao(email);
        Response formulario = visitante.abrirLinkDeRedefinicao(Mailpit.linkDeRedefinicao(email));
        Response resposta = visitante.enviarNovaSenha(formulario, NOVA_SENHA);
        assertTrue(LojaForm.redefinicaoConcluida(resposta), "pré-condição: redefinição concluída (TC-019)");

        String hashDepois = BancoDeDados.hashDaSenha(email);
        assertAll(
                () -> assertNotEquals(hashAntes, hashDepois, "user_pass deve mudar"),
                () -> assertTrue(hashDepois.startsWith("$"), "user_pass deve ser um hash; prefixo: "
                        + hashDepois.substring(0, Math.min(4, hashDepois.length()))),
                () -> assertFalse(hashDepois.contains(NOVA_SENHA), "a senha nunca fica em texto no banco"));
    }
}
