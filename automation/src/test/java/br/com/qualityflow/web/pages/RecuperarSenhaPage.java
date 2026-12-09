package br.com.qualityflow.web.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Page Object de "Perdeu sua senha?" ({@code /my-account/lost-password/}). */
public class RecuperarSenhaPage {

    public static final String CAMINHO = "/my-account/lost-password/";

    private final Page pagina;

    public RecuperarSenhaPage(Page pagina) {
        this.pagina = pagina;
    }

    public RecuperarSenhaPage abrir() {
        pagina.navigate(CAMINHO);
        return this;
    }

    /** Informa o nome de usuário ou e-mail e clica em "Redefinir senha". */
    public RecuperarSenhaPage solicitar(String usuarioOuEmail) {
        Locator formulario = pagina.locator("form.lost_reset_password");
        formulario.getByLabel("Nome de usuário ou e-mail").fill(usuarioOuEmail);
        formulario.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Redefinir senha")).click();
        return this;
    }

    /** Aviso exibido após a solicitação: confirmação ou erro, o que a loja mostrar. */
    public Locator aviso() {
        return pagina.locator(".woocommerce-message, .woocommerce-error").first();
    }
}
