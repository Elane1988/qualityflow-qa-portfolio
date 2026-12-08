package br.com.qualityflow.http;

import br.com.qualityflow.support.BancoDeDados;
import br.com.qualityflow.support.LojaForm;
import br.com.qualityflow.support.Mailpit;
import br.com.qualityflow.support.MassaDeTestes;
import br.com.qualityflow.support.WooApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static br.com.qualityflow.support.MassaDeTestes.SENHA_FORTE;
import static br.com.qualityflow.support.MassaDeTestes.SENHA_FRACA;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * US-004 Recuperação de senha — fluxo completo sem navegador: solicitação pelo formulário,
 * link lido no Mailpit, formulário de nova senha enviado direto ao servidor.
 *
 * <p>Cada teste usa um cliente dedicado, criado pela API e excluído ao final, para não
 * alterar a senha do cliente fixo da massa.</p>
 */
@Tag("http")
@DisplayName("US-004 - Recuperação de senha pelo formulário (HTTP)")
class RedefinicaoFormTest {

    private final List<Integer> criados = new ArrayList<>();

    @AfterEach
    void limparClientesCriados() {
        criados.forEach(WooApi::excluirCliente);
    }

    @Test
    @Tag("TC-021")
    @Tag("defeito-aberto")
    @DisplayName("TC-021 - Nova senha fraca na redefinição é recusada (RN-010) [BUG-001]")
    void recusaNovaSenhaFraca() {
        String email = clienteDedicado("fraca.reset");
        LojaForm visitante = new LojaForm();
        visitante.solicitarRedefinicao(email);
        Response formulario = visitante.abrirLinkDeRedefinicao(Mailpit.linkDeRedefinicao(email));
        assertTrue(LojaForm.formularioDeNovaSenhaExibido(formulario), "pré-condição: link válido");

        Response resposta = visitante.enviarNovaSenha(formulario, SENHA_FRACA);

        Response loginComSenhaFraca = new LojaForm().enviarLogin(email, SENHA_FRACA, false);
        assertAll(
                () -> assertFalse(LojaForm.redefinicaoConcluida(resposta), "a redefinição não deve ser concluída"),
                () -> assertFalse(LojaForm.avisosDeErro(resposta).isEmpty(), "deve indicar senha fraca"),
                () -> assertFalse(LojaForm.sessaoIniciada(loginComSenhaFraca), "login com a senha fraca deve ser recusado"));
    }

    /** Valor limite em torno de 24 h (86400 s): 5 minutos antes e 5 minutos depois. */
    @ParameterizedTest(name = "TC-022 - solicitação com {0} s ({1}): link aceito = {2}")
    @CsvSource({
            "86100, 23h55min, true",
            "86700, 24h05min, false"
    })
    @Tag("TC-022")
    @DisplayName("TC-022 - Link de redefinição vale 24 horas (RN-007)")
    void linkValeVinteEQuatroHoras(long idadeEmSegundos, String idade, boolean linkAceito) {
        String email = clienteDedicado("expira");
        LojaForm visitante = new LojaForm();
        visitante.solicitarRedefinicao(email);
        String link = Mailpit.linkDeRedefinicao(email);

        assertEquals(1, BancoDeDados.envelhecerSolicitacaoDeRedefinicao(email, idadeEmSegundos),
                "pré-condição: solicitação de redefinição gravada no banco");
        Response pagina = visitante.abrirLinkDeRedefinicao(link);

        if (linkAceito) {
            assertTrue(LojaForm.formularioDeNovaSenhaExibido(pagina), "formulário de nova senha deve ser exibido");
        } else {
            assertAll(
                    () -> assertFalse(LojaForm.formularioDeNovaSenhaExibido(pagina), "formulário de nova senha não deve ser exibido"),
                    () -> assertTrue(LojaForm.avisosDeErro(pagina).stream().anyMatch(a -> a.contains("inválida")),
                            "deve avisar que a chave é inválida; avisos: " + LojaForm.avisosDeErro(pagina)));
        }
    }

    /** Cria um cliente só para o teste, com senha forte, e devolve o e-mail. */
    private String clienteDedicado(String prefixo) {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste(prefixo, novo);
        int id = WooApi.api()
                .body(Map.of("email", email, "username", prefixo + "." + novo, "password", SENHA_FORTE))
                .post("/customers")
                .then().statusCode(201)
                .extract().path("id");
        criados.add(id);
        return email;
    }
}
