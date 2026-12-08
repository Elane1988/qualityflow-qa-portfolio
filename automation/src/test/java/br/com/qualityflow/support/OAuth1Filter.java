package br.com.qualityflow.support;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Assina cada requisição com OAuth 1.0a (HMAC-SHA1), como a API REST do WooCommerce exige
 * quando a loja roda em HTTP. Em HTTP, a autenticação Basic é recusada (401).
 *
 * <p>Passos da assinatura (RFC 5849): junta os parâmetros da query com os parâmetros
 * {@code oauth_*}, ordena, monta a "base string" {@code MÉTODO&URL&PARÂMETROS} e assina com
 * o segredo da chave. A assinatura vai na query, junto com os demais {@code oauth_*}.</p>
 */
public class OAuth1Filter implements Filter {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final String chave;
    private final String segredo;

    public OAuth1Filter(String chave, String segredo) {
        this.chave = chave;
        this.segredo = segredo;
    }

    @Override
    public Response filter(FilterableRequestSpecification requisicao,
                           FilterableResponseSpecification resposta,
                           FilterContext contexto) {
        Map<String, String> oauth = new TreeMap<>();
        oauth.put("oauth_consumer_key", chave);
        byte[] nonce = new byte[8];
        ALEATORIO.nextBytes(nonce);
        oauth.put("oauth_nonce", HexFormat.of().formatHex(nonce));
        oauth.put("oauth_signature_method", "HMAC-SHA1");
        oauth.put("oauth_timestamp", String.valueOf(System.currentTimeMillis() / 1000));
        oauth.put("oauth_version", "1.0");

        Map<String, String> todos = new TreeMap<>(oauth);
        requisicao.getQueryParams().forEach((k, v) -> todos.put(k, String.valueOf(v)));

        String parametros = todos.entrySet().stream()
                .map(e -> codificar(e.getKey()) + "=" + codificar(e.getValue()))
                .collect(Collectors.joining("&"));
        String baseString = requisicao.getMethod().toUpperCase()
                + "&" + codificar(urlSemQuery(requisicao.getURI()))
                + "&" + codificar(parametros);

        oauth.put("oauth_signature", assinar(baseString));
        oauth.forEach(requisicao::queryParam);
        return contexto.next(requisicao, resposta);
    }

    private static String urlSemQuery(String uri) {
        URI u = URI.create(uri);
        String porta = u.getPort() == -1 ? "" : ":" + u.getPort();
        return u.getScheme() + "://" + u.getHost() + porta + u.getRawPath();
    }

    private String assinar(String baseString) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            byte[] chaveHmac = (codificar(segredo) + "&").getBytes(StandardCharsets.UTF_8);
            mac.init(new SecretKeySpec(chaveHmac, "HmacSHA1"));
            return Base64.getEncoder().encodeToString(mac.doFinal(baseString.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao assinar a requisição OAuth", e);
        }
    }

    /** Codificação percentual da RFC 3986, exigida pelo OAuth (difere do padrão de formulários). */
    static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }
}
