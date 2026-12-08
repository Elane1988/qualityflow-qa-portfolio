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
    public static final String RECUPERAR_SENHA = "/my-account/lost-password/";

    private static final String PREFIXO_COOKIE_SESSAO = "wordpress_logged_in_";
    private static final Pattern AVISO_DE_ERRO = Pattern.compile(
            "<ul[^>]*class=\"[^\"]*woocommerce-error[^\"]*\"[^>]*>(.*?)</ul>", Pattern.DOTALL);

    private final CookieFilter cookies = new CookieFilter();

    /** Formulário "Cadastre-se" em Minha conta. Um valor nulo é enviado como campo vazio. */
    public Response enviarCadastro(String usuario, String email, String senha) {
        Map<String, String> campos = camposOcultos(MINHA_CONTA, "woocommerce-register-nonce");
        campos.put("username", valor(usuario));
        campos.put("email", valor(email));
        campos.put("password", valor(senha));
        campos.put("register", "Cadastre-se");
        return requisicao().formParams(campos).post(MINHA_CONTA);
    }

    /** Formulário "Entrar" em Minha conta. */
    public Response enviarLogin(String usuarioOuEmail, String senha, boolean lembrarMe) {
        Map<String, String> campos = camposOcultos(MINHA_CONTA, "woocommerce-login-nonce");
        campos.put("username", valor(usuarioOuEmail));
        campos.put("password", valor(senha));
        if (lembrarMe) {
            campos.put("rememberme", "forever");
        }
        campos.put("login", "Acessar");
        return requisicao().formParams(campos).post(MINHA_CONTA);
    }

    /** Formulário "Perdeu sua senha?": pede o e-mail de redefinição. */
    public Response solicitarRedefinicao(String usuarioOuEmail) {
        Map<String, String> campos = camposOcultos(RECUPERAR_SENHA, "woocommerce-lost-password-nonce");
        campos.put("user_login", valor(usuarioOuEmail));
        campos.put("wc_reset_password", "true");
        return requisicao().formParams(campos).post(RECUPERAR_SENHA);
    }

    /**
     * Abre o link recebido por e-mail. A loja guarda a chave num cookie e redireciona para
     * a página do formulário de nova senha; o redirecionamento é seguido aqui, com o cookie.
     *
     * @return a página final: o formulário de nova senha ou o aviso de chave inválida
     */
    public Response abrirLinkDeRedefinicao(String link) {
        Response resposta = requisicao().get(link);
        String destino = resposta.header("Location");
        return destino == null ? resposta : requisicao().get(destino);
    }

    /** Envia a nova senha (nos dois campos) pelo formulário aberto a partir do link. */
    public Response enviarNovaSenha(Response paginaDoFormulario, String novaSenha) {
        Map<String, String> campos = new HashMap<>();
        for (String campo : List.of("reset_key", "reset_login", "woocommerce-reset-password-nonce")) {
            campos.put(campo, valorDoCampo(paginaDoFormulario, campo)
                    .orElseThrow(() -> new IllegalStateException("Campo " + campo + " ausente: o formulário de nova senha não foi exibido")));
        }
        campos.put("password_1", novaSenha);
        campos.put("password_2", novaSenha);
        campos.put("wc_reset_password", "true");
        campos.put("_wp_http_referer", RECUPERAR_SENHA + "?show-reset-form=true");
        return requisicao().formParams(campos).post(RECUPERAR_SENHA);
    }

    /** A página contém o formulário de nova senha (campo {@code password_1}). */
    public static boolean formularioDeNovaSenhaExibido(Response pagina) {
        return valorDoCampo(pagina, "reset_key").isPresent();
    }

    /** Após uma redefinição aceita, a loja redireciona para Minha conta com {@code password-reset=true}. */
    public static boolean redefinicaoConcluida(Response resposta) {
        String destino = resposta.header("Location");
        return destino != null && destino.contains("password-reset=true");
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

    private Map<String, String> camposOcultos(String pagina, String nomeDoNonce) {
        Response resposta = requisicao().get(pagina);
        String nonce = valorDoCampo(resposta, nomeDoNonce).orElseThrow(() -> new IllegalStateException(
                "Nonce " + nomeDoNonce + " não encontrado em " + pagina + " (HTTP " + resposta.statusCode() + ")"));
        Map<String, String> campos = new HashMap<>();
        campos.put(nomeDoNonce, nonce);
        campos.put("_wp_http_referer", pagina);
        return campos;
    }

    /** Valor de um campo de formulário ({@code <input name="...">}) da página. */
    private static Optional<String> valorDoCampo(Response pagina, String nome) {
        String valor = pagina.htmlPath().getString("**.find { it.@name == '" + nome + "' }?.@value");
        return valor == null || valor.isBlank() ? Optional.empty() : Optional.of(valor);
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
