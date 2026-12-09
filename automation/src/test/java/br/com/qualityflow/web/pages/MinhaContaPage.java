package br.com.qualityflow.web.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

/**
 * Page Object da página "Minha conta" ({@code /my-account/}): formulário "Entrar",
 * formulário "Cadastre-se" e, com sessão, o painel e o menu da conta.
 *
 * <p>Os elementos são localizados pelo que o cliente vê (rótulo, papel e nome acessível),
 * não por XPath. Classes CSS só onde a tela não oferece um nome acessível (avisos).</p>
 */
public class MinhaContaPage {

    public static final String CAMINHO = "/my-account/";

    private static final Pattern SENHA = Pattern.compile("^Senha");

    private final Page pagina;

    public MinhaContaPage(Page pagina) {
        this.pagina = pagina;
    }

    public MinhaContaPage abrir() {
        pagina.navigate(CAMINHO);
        return this;
    }

    /** Preenche "Entrar" e clica em "Acessar". */
    public MinhaContaPage entrar(String usuarioOuEmail, String senha) {
        Locator formulario = formularioDeLogin();
        formulario.getByLabel("Nome de usuário ou e-mail").fill(usuarioOuEmail);
        // "^Senha": o botão "Mostrar senha" também tem "senha" no nome acessível.
        formulario.getByLabel(SENHA).fill(senha);
        formulario.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Acessar")).click();
        return this;
    }

    /** Clica em "Sair" no menu da conta. */
    public MinhaContaPage sair() {
        menuDaConta().getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Sair")).click();
        return this;
    }

    public Locator formularioDeLogin() {
        return pagina.locator("form.woocommerce-form-login");
    }

    public Locator menuDaConta() {
        return pagina.locator("nav.woocommerce-MyAccount-navigation");
    }

    public Locator conteudoDaConta() {
        return pagina.locator(".woocommerce-MyAccount-content");
    }

    /** Aviso de erro exibido pelo WooCommerce (lista {@code ul.woocommerce-error}). */
    public Locator avisoDeErro() {
        return pagina.locator("ul.woocommerce-error");
    }
}
