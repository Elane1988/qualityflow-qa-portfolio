package br.com.qualityflow.support;

import br.com.qualityflow.config.Config;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Envia os formulários da loja direto ao servidor, sem navegador (decisão da PEND-011).
 *
 * <p>Simula o que o navegador faz: abre a página, guarda os cookies, lê os campos ocultos do
 * formulário (o <b>nonce</b>, token que o WordPress exige contra envio forjado) e faz o POST.
 * Como não há navegador, a validação da tela (campos obrigatórios, medidor de força) não
 * participa: o que se testa é a regra no <b>servidor</b>.</p>
 *
 * <p>Cada instância é um "visitante" com seus próprios cookies. Redirecionamentos não são
 * seguidos, para que os cookies da resposta do POST possam ser lidos.</p>
 */
public class LojaForm {

    public static final String MINHA_CONTA = "/my-account/";

    private static final String PREFIXO_COOKIE_SESSAO = "wordpress_logged_in_";
    private static final Pattern AVISO_DE_ERRO = Pattern.compile(
            "<ul[^>]*class=\"[^\"]*woocommerce-error[^\"]*\"[^>]*>(.*?)</ul>", Pattern.DOTALL);

    private final CookieFilter cookies = new CookieFilter();

    /** Formulário "Cadastre-se" em Minha conta. Um valor nulo é enviado como campo vazio. */
    public Response enviarCadastro(String usuario, String email, String senha) {
        Map<String, String> campos = camposOcultos("woocommerce-register-nonce");
        campos.put("username", valor(usuario));
        campos.put("email", valor(email));
        campos.put("password", valor(senha));
        campos.put("register", "Cadastre-se");
        return requisicao().formParams(campos).post(MINHA_CONTA);
    }

    /** Formulário "Entrar" em Minha conta. */
    public Response enviarLogin(String usuarioOuEmail, String senha, boolean lembrarMe) {
        Map<String, String> campos = camposOcultos("woocommerce-login-nonce");
        campos.put("username", valor(usuarioOuEmail));
        campos.put("password", valor(senha));
        if (lembrarMe) {
            campos.put("rememberme", "forever");
        }
        campos.put("login", "Acessar");
        return requisicao().formParams(campos).post(MINHA_CONTA);
    }

    /** Cookie de sessão autenticada ({@code wordpress_logged_in_*}), se a resposta criou um. */
    public static Optional<Cookie> cookieDeSessao(Response resposta) {
        return resposta.getDetailedCookies().asList().stream()
                .filter(c -> c.getName().startsWith(PREFIXO_COOKIE_SESSAO))
                .findFirst();
    }

    public static boolean sessaoIniciada(Response resposta) {
        return cookieDeSessao(resposta).isPresent();
    }

    /** Textos dos avisos de erro exibidos pela loja (bloco {@code woocommerce-error}). */
    public static List<String> avisosDeErro(Response resposta) {
        List<String> avisos = new ArrayList<>();
        Matcher m = AVISO_DE_ERRO.matcher(resposta.asString());
        while (m.find()) {
            String texto = m.group(1).replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").strip();
            avisos.add(texto);
        }
        return avisos;
    }

    private Map<String, String> camposOcultos(String nomeDoNonce) {
        Response pagina = requisicao().get(MINHA_CONTA);
        String nonce = pagina.htmlPath()
                .getString("**.find { it.@name == '" + nomeDoNonce + "' }.@value");
        if (nonce == null || nonce.isBlank()) {
            throw new IllegalStateException("Nonce " + nomeDoNonce + " não encontrado em " + MINHA_CONTA
                    + " (HTTP " + pagina.statusCode() + ")");
        }
        Map<String, String> campos = new HashMap<>();
        campos.put(nomeDoNonce, nonce);
        campos.put("_wp_http_referer", MINHA_CONTA);
        return campos;
    }

    private RequestSpecification requisicao() {
        return given()
                .config(RestAssuredConfig.config().encoderConfig(
                        EncoderConfig.encoderConfig().defaultContentCharset("UTF-8")))
                .baseUri(Config.urlDaLoja())
                .filter(cookies)
                .redirects().follow(false);
    }

    private static String valor(String v) {
        return v == null ? "" : v;
    }
}
