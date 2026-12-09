package br.com.qualityflow.web;

import br.com.qualityflow.config.Config;
import br.com.qualityflow.support.Mailpit;
import br.com.qualityflow.support.MassaDeTestes;
import br.com.qualityflow.support.WooApi;
import br.com.qualityflow.web.pages.MinhaContaPage;
import br.com.qualityflow.web.pages.NovaSenhaPage;
import br.com.qualityflow.web.pages.RecuperarSenhaPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static br.com.qualityflow.support.MassaDeTestes.EMAIL_EXISTENTE;
import static br.com.qualityflow.support.MassaDeTestes.SENHA_FORTE;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * US-004 Recuperação de senha pela tela, com o e-mail lido no Mailpit.
 * Casos de teste em docs/test-cases/EP-01-conta-do-cliente.md.
 */
@DisplayName("US-004 - Recuperação de senha pela loja (Web)")
class RecuperacaoDeSenhaWebTest extends WebTest {

    private static final String CONFIRMACAO = "O e-mail de redefinição de senha foi enviado.";
    private static final String EMAIL_INEXISTENTE = "nao.existe@qualityflow.test";
    private static final String NOVA_SENHA = "Qf#Nova-2026!forte";

    private final List<Integer> criados = new ArrayList<>();

    @AfterEach
    void limparClientesCriados() {
        criados.forEach(WooApi::excluirCliente);
    }

    /** Só pede o e-mail: a senha do cliente fixo não muda. */
    @ParameterizedTest(name = "TC-018 - solicitar com {0}")
    @ValueSource(strings = {EMAIL_EXISTENTE, "cliente.existente"})
    @Tag("TC-018")
    @DisplayName("TC-018 - Solicitar redefinição envia o e-mail com o link (RN-006)")
    void solicitarRedefinicao(String identificador) {
        int recebidosAntes = Mailpit.quantidadeDeMensagens(EMAIL_EXISTENTE);

        RecuperarSenhaPage recuperar = new RecuperarSenhaPage(pagina).abrir().solicitar(identificador);

        assertThat(recuperar.aviso()).containsText(CONFIRMACAO);
        Mailpit.aguardarQuantidadeDeMensagens(EMAIL_EXISTENTE, recebidosAntes + 1);
        String link = Mailpit.linkDeRedefinicao(EMAIL_EXISTENTE);
        assertAll(
                () -> assertEquals("Redefina sua senha para QualityFlow",
                        Mailpit.assuntoDaMensagemMaisRecente(EMAIL_EXISTENTE), "assunto do e-mail"),
                () -> assertTrue(link.contains("key=") && link.contains("id="), "link com key= e id=: " + link));
    }

    @Test
    @Tag("TC-019")
    @Tag("smoke")
    @DisplayName("TC-019 - Definir nova senha pelo link: a nova entra, a antiga não (RN-006, RN-010)")
    void definirNovaSenhaPeloLink() {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste("reset", novo);
        criados.add(WooApi.criarCliente(email, "reset." + novo, SENHA_FORTE));

        new RecuperarSenhaPage(pagina).abrir().solicitar(email);
        NovaSenhaPage novaSenha = new NovaSenhaPage(pagina)
                .abrirLink(Mailpit.linkDeRedefinicao(email))
                .definir(NOVA_SENHA);
        assertThat(novaSenha.confirmacao()).containsText("Sua senha foi redefinida com êxito.");

        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir().entrar(email, NOVA_SENHA);
        assertThat(minhaConta.menuDaConta().getByText("Sair")).isVisible();

        minhaConta.sair();
        minhaConta.abrir().entrar(email, SENHA_FORTE);
        assertThat(minhaConta.avisoDeErro()).containsText("incorreta");
        assertThat(minhaConta.menuDaConta()).hasCount(0);
    }

    @Test
    @Tag("TC-023")
    @Tag("defeito-aberto")
    @DisplayName("TC-023 - Solicitação de redefinição não revela se o e-mail tem conta (RN-012) [BUG-004]")
    void solicitacaoNaoRevelaContas() {
        int recebidosAntes = Mailpit.quantidadeDeMensagens(EMAIL_EXISTENTE);
        RecuperarSenhaPage recuperar = new RecuperarSenhaPage(pagina);

        String mensagemContaExistente = recuperar.abrir().solicitar(EMAIL_EXISTENTE).aviso().innerText().trim();
        String mensagemContaInexistente = recuperar.abrir().solicitar(EMAIL_INEXISTENTE).aviso().innerText().trim();

        // Quando o e-mail da conta existente chega, o envio da tentativa já foi processado.
        Mailpit.aguardarQuantidadeDeMensagens(EMAIL_EXISTENTE, recebidosAntes + 1);
        assertAll(
                () -> assertEquals(mensagemContaExistente, mensagemContaInexistente, "as mensagens devem ser idênticas"),
                () -> assertEquals(0, Mailpit.quantidadeDeMensagens(EMAIL_INEXISTENTE),
                        "nenhum e-mail para o endereço sem conta"));
    }
}
