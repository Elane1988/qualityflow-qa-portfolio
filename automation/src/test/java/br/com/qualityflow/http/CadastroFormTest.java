package br.com.qualityflow.http;

import br.com.qualityflow.support.LojaForm;
import br.com.qualityflow.support.MassaDeTestes;
import br.com.qualityflow.support.WooApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static br.com.qualityflow.support.MassaDeTestes.SENHA_FORTE;
import static br.com.qualityflow.support.MassaDeTestes.SENHA_FRACA;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * US-001 Cadastro de cliente — formulário "Cadastre-se" enviado direto ao servidor.
 *
 * <p>TC-004 usa uma tabela de decisão com um campo vazio por vez. A linha do e-mail vazio
 * passa; as linhas de usuário e senha vazios falham pelo BUG-002 e ficam no reteste.</p>
 */
@Tag("http")
@DisplayName("US-001 - Cadastro de cliente pelo formulário (HTTP)")
class CadastroFormTest {

    /** E-mails ou termos usados no teste, para remover qualquer conta criada indevidamente. */
    private final List<String> paraLimpar = new ArrayList<>();

    @AfterEach
    void limparContasCriadas() {
        paraLimpar.forEach(termo -> WooApi.idsDeClientesComTermo(termo).forEach(WooApi::excluirCliente));
    }

    @Test
    @Tag("TC-004")
    @DisplayName("TC-004 linha 2 - Cadastro com e-mail vazio é recusado pelo servidor")
    void recusaEmailVazio() {
        String usuario = "vazio2." + MassaDeTestes.novo();
        paraLimpar.add(usuario);

        Response resposta = new LojaForm().enviarCadastro(usuario, null, SENHA_FORTE);

        assertAll(
                () -> assertFalse(LojaForm.sessaoIniciada(resposta), "não deve iniciar sessão"),
                () -> assertTrue(LojaForm.avisosDeErro(resposta).stream()
                                .anyMatch(a -> a.contains("e-mail válido")),
                        "deve avisar sobre o e-mail; avisos: " + LojaForm.avisosDeErro(resposta)),
                () -> assertEquals(List.of(), WooApi.idsDeClientesComTermo(usuario), "nenhuma conta criada"));
    }

    /**
     * BUG-001, ponto de entrada A: o formulário enviado sem o bloqueio do medidor do
     * navegador. Complementa o TC-007 (Web), que verifica o bloqueio na tela.
     */
    @Test
    @Tag("TC-007")
    @Tag("BUG-001")
    @DisplayName("TC-007 (servidor) - Cadastro com senha fraca é recusado pelo servidor (RN-010) [regressão do BUG-001]")
    void recusaSenhaFracaNoServidor() {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste("fraca.form", novo);
        paraLimpar.add(email);

        Response resposta = new LojaForm().enviarCadastro("fraca.form." + novo, email, SENHA_FRACA);

        assertAll(
                () -> assertFalse(LojaForm.sessaoIniciada(resposta), "não deve iniciar sessão"),
                () -> assertTrue(LojaForm.avisosDeErro(resposta).stream().anyMatch(a -> a.contains("12 caracteres")),
                        "deve explicar a regra de senha; avisos: " + LojaForm.avisosDeErro(resposta)),
                () -> assertEquals(List.of(), WooApi.idsDeClientesComEmail(email), "nenhuma conta criada"));
    }

    @ParameterizedTest(name = "TC-004 linha {index} - campo vazio: {0}")
    @ValueSource(strings = {"usuario", "senha"})
    @Tag("TC-004")
    @Tag("defeito-aberto")
    @DisplayName("TC-004 linhas 1 e 3 - Cadastro com usuário ou senha vazios é recusado [BUG-002]")
    void recusaUsuarioOuSenhaVazios(String campoVazio) {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste("vazio", novo);
        paraLimpar.add(email);

        String usuario = campoVazio.equals("usuario") ? null : "vazio." + novo;
        String senha = campoVazio.equals("senha") ? null : SENHA_FORTE;
        Response resposta = new LojaForm().enviarCadastro(usuario, email, senha);

        assertAll(
                () -> assertFalse(LojaForm.sessaoIniciada(resposta), "não deve iniciar sessão"),
                () -> assertFalse(LojaForm.avisosDeErro(resposta).isEmpty(), "deve exibir aviso de erro"),
                () -> assertEquals(List.of(), WooApi.idsDeClientesComEmail(email), "nenhuma conta criada"));
    }
}
