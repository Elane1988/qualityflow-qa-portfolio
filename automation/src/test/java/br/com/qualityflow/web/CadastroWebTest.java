package br.com.qualityflow.web;

import br.com.qualityflow.support.BancoDeDados;
import br.com.qualityflow.support.Mailpit;
import br.com.qualityflow.support.MassaDeTestes;
import br.com.qualityflow.support.WooApi;
import br.com.qualityflow.web.pages.MinhaContaPage;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static br.com.qualityflow.support.MassaDeTestes.SENHA_FORTE;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * US-001 Cadastro de cliente pela tela, no navegador.
 * Casos de teste em docs/test-cases/EP-01-conta-do-cliente.md.
 */
@DisplayName("US-001 - Cadastro de cliente pela loja (Web)")
class CadastroWebTest extends WebTest {

    private final List<String> paraLimpar = new ArrayList<>();

    @AfterEach
    void limparContasCriadas() {
        paraLimpar.forEach(email -> WooApi.idsDeClientesComEmail(email).forEach(WooApi::excluirCliente));
    }

    @Test
    @Tag("TC-002")
    @Tag("smoke")
    @DisplayName("TC-002 - Cadastro com dados válidos e novo login com o nome de usuário (RN-011, RN-013)")
    void cadastroComDadosValidos() {
        String usuario = "cliente." + MassaDeTestes.novo();
        String email = usuario + "@qualityflow.test";
        paraLimpar.add(email);
        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir();

        minhaConta.preencherCadastro(usuario, email, SENHA_FORTE);
        assertThat(minhaConta.medidorDeSenha()).hasText("Forte");
        minhaConta.cadastrar();

        // Comportamento observado O-03: a loja entra na conta e envia e-mail de boas-vindas.
        assertThat(minhaConta.conteudoDaConta()).containsText("Olá, " + usuario);
        assertEquals("Sua conta em QualityFlow foi criada!", Mailpit.assuntoDaMensagemMaisRecente(email),
                "e-mail de boas-vindas");

        minhaConta.sair();
        minhaConta.abrir().entrar(usuario, SENHA_FORTE);
        assertThat(minhaConta.conteudoDaConta()).containsText("Olá, " + usuario);
        assertThat(minhaConta.menuDaConta().getByText("Sair")).isVisible();
    }

    /** Classe inválida da partição de equivalência "senha"; a válida é o TC-002. */
    @ParameterizedTest(name = "TC-007 linha {index} - senha \"{0}\": medidor \"{1}\"")
    @CsvSource({
            "123456,      Muito fraca",
            "senha,       Fraca",
            "qualityflow, Muito fraca"
    })
    @Tag("TC-007")
    @DisplayName("TC-007 - Senha fraca bloqueia o cadastro na tela (RN-010)")
    void senhaFracaBloqueiaCadastro(String senha, String forcaEsperada) {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste("fraca", novo);
        paraLimpar.add(email);
        MinhaContaPage minhaConta = new MinhaContaPage(pagina).abrir();

        minhaConta.preencherCadastro("fraca." + novo, email, senha);

        assertThat(minhaConta.medidorDeSenha()).hasText(forcaEsperada + " - Digite uma senha segura.");
        assertThat(minhaConta.botaoCadastrar()).isDisabled();

        // Tenta clicar mesmo assim: o navegador ignora o clique no botão desabilitado.
        minhaConta.botaoCadastrar().click(new Locator.ClickOptions().setForce(true));
        assertThat(minhaConta.formularioDeCadastro()).isVisible();
        assertThat(minhaConta.menuDaConta()).hasCount(0);
        assertEquals(List.of(), BancoDeDados.contasComEmail(email), "nenhuma conta criada");
    }
}
