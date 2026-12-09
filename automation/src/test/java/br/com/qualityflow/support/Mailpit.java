package br.com.qualityflow.support;

import br.com.qualityflow.config.Config;
import io.restassured.path.json.JsonPath;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Lê a caixa de e-mails de teste pela API do Mailpit ({@code /api/v1}).
 * Os e-mails da loja local nunca saem da máquina: todos caem aqui.
 */
public final class Mailpit {

    private static final Pattern LINK_DE_REDEFINICAO =
            Pattern.compile("https?://[^\\s\"<>]*lost-password/\\?key=[^\\s\"<>]+");
    private static final Duration ESPERA_MAXIMA = Duration.ofSeconds(15);

    private Mailpit() {
    }

    /**
     * Link de redefinição do e-mail mais recente enviado ao destinatário. O envio é
     * assíncrono, então a busca é repetida por alguns segundos antes de falhar.
     */
    public static String linkDeRedefinicao(String destinatario) {
        Instant limite = Instant.now().plus(ESPERA_MAXIMA);
        while (Instant.now().isBefore(limite)) {
            Optional<String> link = idDaMensagemMaisRecente(destinatario)
                    .map(Mailpit::textoDaMensagem)
                    .flatMap(Mailpit::extrairLink);
            if (link.isPresent()) {
                return link.get();
            }
            pausar();
        }
        throw new AssertionError("Nenhum e-mail de redefinição para " + destinatario + " em "
                + ESPERA_MAXIMA.toSeconds() + " s");
    }

    /**
     * Assunto do e-mail mais recente enviado ao destinatário, aguardando o envio assíncrono.
     */
    public static String assuntoDaMensagemMaisRecente(String destinatario) {
        Instant limite = Instant.now().plus(ESPERA_MAXIMA);
        while (Instant.now().isBefore(limite)) {
            Optional<String> assunto = mensagemMaisRecente(destinatario).map(m -> String.valueOf(m.get("Subject")));
            if (assunto.isPresent()) {
                return assunto.get();
            }
            pausar();
        }
        throw new AssertionError("Nenhum e-mail para " + destinatario + " em " + ESPERA_MAXIMA.toSeconds() + " s");
    }

    private static Optional<String> idDaMensagemMaisRecente(String destinatario) {
        return mensagemMaisRecente(destinatario).map(m -> String.valueOf(m.get("ID")));
    }

    private static Optional<Map<String, Object>> mensagemMaisRecente(String destinatario) {
        JsonPath lista = given().baseUri(Config.urlDoMailpit())
                .queryParam("query", "to:\"" + destinatario + "\"")
                .get("/api/v1/search").jsonPath();
        List<Map<String, Object>> mensagens = lista.getList("messages");
        return mensagens == null || mensagens.isEmpty() ? Optional.empty() : Optional.of(mensagens.get(0));
    }

    private static String textoDaMensagem(String id) {
        return given().baseUri(Config.urlDoMailpit())
                .get("/api/v1/message/{id}", id).jsonPath().getString("Text");
    }

    private static Optional<String> extrairLink(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        Matcher m = LINK_DE_REDEFINICAO.matcher(texto);
        return m.find() ? Optional.of(m.group().replace("&amp;", "&")) : Optional.empty();
    }

    private static void pausar() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
