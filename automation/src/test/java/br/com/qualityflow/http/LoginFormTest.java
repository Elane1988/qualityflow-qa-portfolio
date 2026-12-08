package br.com.qualityflow.http;

import br.com.qualityflow.config.Config;
import br.com.qualityflow.support.LojaForm;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static br.com.qualityflow.support.MassaDeTestes.EMAIL_EXISTENTE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** US-002 Login do cliente — formulário "Entrar" enviado direto ao servidor. */
@Tag("http")
@DisplayName("US-002 - Login do cliente pelo formulário (HTTP)")
class LoginFormTest {

    /** Tolerância do TC-014 entre o relógio do teste e o do servidor. */
    private static final long TOLERANCIA_SEGUNDOS = 60;

    @ParameterizedTest(name = "TC-011 linha {index} - {0} vazio")
    @CsvSource({
            "usuário, obrigatório",
            "senha,   senha está vazio"
    })
    @Tag("TC-011")
    @DisplayName("TC-011 - Login com campo obrigatório vazio é recusado (RN-002)")
    void recusaCampoObrigatorioVazio(String campoVazio, String trechoDoAviso) {
        boolean semUsuario = campoVazio.equals("usuário");
        String usuario = semUsuario ? null : EMAIL_EXISTENTE;
        String senha = semUsuario ? Config.senhaClienteExistente() : null;

        Response resposta = new LojaForm().enviarLogin(usuario, senha, false);

        assertAll(
                () -> assertFalse(LojaForm.sessaoIniciada(resposta), "não deve iniciar sessão"),
                () -> assertTrue(LojaForm.avisosDeErro(resposta).stream().anyMatch(a -> a.contains(trechoDoAviso)),
                        "deve avisar que o campo é obrigatório; avisos: " + LojaForm.avisosDeErro(resposta)));
    }

    /**
     * Valor limite da duração da sessão. O cookie {@code wordpress_logged_in_*} tem o formato
     * {@code usuário|expiração|token|assinatura}: a expiração é lida sem esperar dias.
     */
    @ParameterizedTest(name = "TC-014 - Lembre-me = {0}: sessão de {1} s")
    @CsvSource({
            "false, 172800",
            "true,  1209600"
    })
    @Tag("TC-014")
    @DisplayName("TC-014 - Duração da sessão com e sem \"Lembre-me\" (RN-004, RN-005)")
    void duracaoDaSessao(boolean lembrarMe, long duracaoEsperada) {
        long agora = Instant.now().getEpochSecond();

        Response resposta = new LojaForm().enviarLogin(EMAIL_EXISTENTE, Config.senhaClienteExistente(), lembrarMe);

        Cookie cookie = LojaForm.cookieDeSessao(resposta)
                .orElseThrow(() -> new AssertionError("login não iniciou sessão; avisos: "
                        + LojaForm.avisosDeErro(resposta)));
        String[] partes = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8).split("\\|");
        long expiracaoDaSessao = Long.parseLong(partes[1]);

        assertAll(
                () -> assertEquals(4, partes.length, "formato usuário|expiração|token|assinatura"),
                () -> assertEquals(duracaoEsperada, expiracaoDaSessao - agora, TOLERANCIA_SEGUNDOS,
                        "duração da sessão (expiração - agora)"),
                () -> {
                    if (lembrarMe) {
                        assertNotNull(cookie.getExpiryDate(), "com Lembre-me, o cookie tem data própria");
                        assertTrue(cookie.getExpiryDate().toInstant().getEpochSecond() >= expiracaoDaSessao,
                                "o cookie não pode vencer antes da sessão");
                    } else {
                        assertNull(cookie.getExpiryDate(), "sem Lembre-me, é cookie de sessão do navegador");
                    }
                });
    }
}
