package br.com.qualityflow.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuração dos testes.
 *
 * <p>Ordem de leitura de cada chave: variável de ambiente (usada no CI) e, se ela não
 * existir, o arquivo {@code environment/.env} do ambiente local. O .env fica fora do Git.
 * O caminho do arquivo pode ser trocado com {@code -Dqf.env=<caminho>}.</p>
 */
public final class Config {

    private static final Map<String, String> ARQUIVO_ENV = lerArquivoEnv();

    private Config() {
    }

    public static String urlDaLoja() {
        return obrigatoria("WP_URL");
    }

    public static String chaveApi() {
        return obrigatoria("WC_API_CONSUMER_KEY");
    }

    public static String segredoApi() {
        return obrigatoria("WC_API_CONSUMER_SECRET");
    }

    /** Senha do cliente fixo da massa (M-01), definida pelo test-data.sh. */
    public static String senhaClienteExistente() {
        return obrigatoria("TEST_CUSTOMER_PASSWORD");
    }

    /** Mailpit, a caixa de e-mails de teste. MAILPIT_URL tem prioridade sobre MAILPIT_PORT. */
    public static String urlDoMailpit() {
        String url = opcional("MAILPIT_URL");
        return url != null ? url : "http://localhost:" + obrigatoria("MAILPIT_PORT");
    }

    /** Conexão JDBC com o MySQL da loja, exposto no host pela porta DB_PORT. */
    public static String urlDoBanco() {
        String host = opcional("DB_HOST");
        return "jdbc:mysql://" + (host != null ? host : "localhost") + ":" + obrigatoria("DB_PORT")
                + "/" + obrigatoria("DB_NAME");
    }

    public static String usuarioDoBanco() {
        return obrigatoria("DB_USER");
    }

    public static String senhaDoBanco() {
        return obrigatoria("DB_PASSWORD");
    }

    static String opcional(String chave) {
        String valor = System.getenv(chave);
        if (valor == null || valor.isBlank()) {
            valor = ARQUIVO_ENV.get(chave);
        }
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    static String obrigatoria(String chave) {
        String valor = System.getenv(chave);
        if (valor == null || valor.isBlank()) {
            valor = ARQUIVO_ENV.get(chave);
        }
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Configuração ausente: " + chave
                    + ". Defina a variável de ambiente ou preencha environment/.env.");
        }
        return valor.trim();
    }

    private static Map<String, String> lerArquivoEnv() {
        Path arquivo = Path.of(System.getProperty("qf.env", "../environment/.env"));
        Map<String, String> valores = new HashMap<>();
        if (!Files.exists(arquivo)) {
            return valores;
        }
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                String texto = linha.strip();
                int igual = texto.indexOf('=');
                if (texto.isEmpty() || texto.startsWith("#") || igual < 1) {
                    continue;
                }
                valores.put(texto.substring(0, igual).strip(), texto.substring(igual + 1).strip());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler " + arquivo, e);
        }
        return valores;
    }
}
