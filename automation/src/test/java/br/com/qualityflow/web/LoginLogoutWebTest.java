package br.com.qualityflow.web;

import br.com.qualityflow.config.Config;
import br.com.qualityflow.web.pages.MinhaContaPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static br.com.qualityflow.support.MassaDeTestes.EMAIL_EXISTENTE;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * US-002 Login e US-003 Logout pela tela, no navegador, como o cliente usa a loja.
 * Casos de teste em docs/test-cases/EP-01-conta-do-cliente.md.
 */
@DisplayName("US-002/US-003 - Login e logout pela loja (Web)")
class LoginLogoutWebTest extends WebTest {

    private static final String USUARIO_EXISTENTE = "cliente.existente";
    /** Nome de exibição do cliente fixo (environment/test-data.sh), usado na saudação. */
    private static final String NOME_EXIBIDO = "Cliente Existente";
    private static final String SENHA_ERRADA = "SenhaErrada#123";

    @ParameterizedTest(name = "TC-010 - entrar com {0}")
    @ValueSource(strings = {EMAIL_EXISTENTE, USUARIO_EXISTENTE})
    @Tag("TC-010")
    @Tag("smoke")
    @DisplayName("TC-010 - Login com credenciais válidas exibe o painel da conta (RN-001)")
    void loginComCredenciaisValidas(String identificador) {
        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir()
                .entrar(identificador, Config.senhaClienteExistente());

        assertThat(minhaConta.conteudoDaConta()).containsText("Olá, " + NOME_EXIBIDO);
        assertThat(minhaConta.menuDaConta().getByText("Sair")).isVisible();
        assertThat(minhaConta.formularioDeLogin()).hasCount(0);
    }

    @Test
    @Tag("TC-013")
    @Tag("defeito-aberto")
    @DisplayName("TC-013 - Erro de login não revela se o e-mail tem conta (RN-012) [BUG-003]")
    void erroDeLoginNaoRevelaContas() {
        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir().entrar(EMAIL_EXISTENTE, SENHA_ERRADA);
        String mensagemContaExistente = minhaConta.avisoDeErro().innerText().trim();

        minhaConta.abrir().entrar("nao.existe@qualityflow.test", SENHA_ERRADA);
        String mensagemContaInexistente = minhaConta.avisoDeErro().innerText().trim();

        assertAll(
                () -> assertEquals(mensagemContaInexistente, mensagemContaExistente, "as mensagens devem ser idênticas"),
                () -> assertFalse(mensagemContaExistente.contains(EMAIL_EXISTENTE), "a mensagem não deve repetir o e-mail"));
    }

    @Test
    @Tag("TC-016")
    @Tag("smoke")
    @DisplayName("TC-016 - Sair da conta encerra a sessão (RN-008)")
    void sairDaConta() {
        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir()
                .entrar(USUARIO_EXISTENTE, Config.senhaClienteExistente());
        assertThat(minhaConta.menuDaConta()).isVisible();

        minhaConta.sair();
        pagina.reload();

        assertThat(minhaConta.formularioDeLogin()).isVisible();
        assertThat(minhaConta.menuDaConta()).hasCount(0);
        assertTrue(contexto.cookies().stream().noneMatch(c -> c.name.startsWith("wordpress_logged_in_")),
                "o cookie de sessão deve deixar de existir");
    }

    @ParameterizedTest(name = "TC-017 - acessar {0} depois de sair")
    @ValueSource(strings = {"/my-account/orders/", "/my-account/edit-account/"})
    @Tag("TC-017")
    @DisplayName("TC-017 - Área do cliente bloqueada após sair (RN-008)")
    void areaDoClienteBloqueadaAposSair(String endereco) {
        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir()
                .entrar(USUARIO_EXISTENTE, Config.senhaClienteExistente());
        minhaConta.sair();

        pagina.navigate(endereco);

        assertThat(minhaConta.formularioDeLogin()).isVisible();
        assertThat(minhaConta.conteudoDaConta()).hasCount(0);
        assertFalse(pagina.content().contains(EMAIL_EXISTENTE), "nenhum dado do cliente deve aparecer");
    }
}
