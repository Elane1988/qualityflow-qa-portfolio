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
