package br.com.qualityflow.web;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Quando um teste Web falha, salva em {@code target/evidencias} a captura da tela e o trace
 * do Playwright (abrir com {@code npx playwright show-trace arquivo.zip} ou em
 * trace.playwright.dev). Quando passa, o trace é descartado.
 */
class EvidenciaEmFalha implements AfterTestExecutionCallback {

    private static final Path PASTA = Paths.get("target", "evidencias");

    @Override
    public void afterTestExecution(ExtensionContext execucao) {
        WebTest teste = (WebTest) execucao.getRequiredTestInstance();
        if (teste.contexto == null) {
            return;
        }
        if (execucao.getExecutionException().isEmpty()) {
            teste.contexto.tracing().stop();
            return;
        }
        String nome = nomeDoArquivo(execucao);
        teste.pagina.screenshot(new Page.ScreenshotOptions().setPath(PASTA.resolve(nome + ".png")).setFullPage(true));
        teste.contexto.tracing().stop(new Tracing.StopOptions().setPath(PASTA.resolve(nome + "-trace.zip")));
    }

    private static String nomeDoArquivo(ExtensionContext execucao) {
        return (execucao.getRequiredTestClass().getSimpleName() + "-" + execucao.getDisplayName())
                .replaceAll("[^\\p{L}\\p{N}._-]+", "_");
    }
}
