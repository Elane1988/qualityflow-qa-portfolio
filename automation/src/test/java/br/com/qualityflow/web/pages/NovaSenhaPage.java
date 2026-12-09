package br.com.qualityflow.web.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Page Object do formulário "Nova senha", aberto pelo link do e-mail de redefinição. */
public class NovaSenhaPage {

    private final Page pagina;

    public NovaSenhaPage(Page pagina) {
        this.pagina = pagina;
    }

    /** Abre o link recebido por e-mail (a loja redireciona para o formulário). */
    public NovaSenhaPage abrirLink(String link) {
        pagina.navigate(link);
        return this;
    }

    /**
     * Digita a nova senha nos dois campos e clica em "Salvar". Espera a biblioteca do medidor
     * de força (zxcvbn), como no cadastro: sem ela, o botão não é liberado.
     */
    public NovaSenhaPage definir(String novaSenha) {
        pagina.waitForFunction("() => typeof window.zxcvbn === 'function'");
        Locator formulario = formulario();
        formulario.getByLabel("Nova senha").pressSequentially(novaSenha);
        formulario.getByLabel("Digite sua senha novamente").pressSequentially(novaSenha);
        formulario.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Salvar")).click();
        return this;
    }

    public Locator formulario() {
        return pagina.locator("form.lost_reset_password");
    }

    /** Confirmação exibida pela loja depois de salvar. */
    public Locator confirmacao() {
        return pagina.locator(".woocommerce-message");
    }
}
