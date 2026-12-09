package br.com.qualityflow.web;

import br.com.qualityflow.config.Config;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Base dos testes Web (Playwright for Java, Chromium).
 *
 * <ul>
 *   <li>Um navegador por classe de teste; um <b>contexto novo por teste</b> (cookies e
 *       armazenamento limpos), para que nenhum teste herde a sessão de outro.</li>
 *   <li>Sem janela por padrão; {@code -Dheadless=false} para assistir.</li>
 *   <li>O trace do Playwright é gravado em todo teste e salvo só quando ele falha
 *       ({@link EvidenciaEmFalha}).</li>
 * </ul>
 */
@Tag("web")
@ExtendWith(EvidenciaEmFalha.class)
public abstract class WebTest {

    private static Playwright playwright;
    private static Browser navegador;

    protected BrowserContext contexto;
    protected Page pagina;

    @BeforeAll
    static void abrirNavegador() {
        playwright = Playwright.create();
        boolean semJanela = Boolean.parseBoolean(System.getProperty("headless", "true"));
        navegador = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(semJanela));
    }

    @AfterAll
    static void fecharNavegador() {
        if (playwright != null) {
            playwright.close();
        }
    }

    @BeforeEach
    void abrirContexto() {
        contexto = navegador.newContext(new Browser.NewContextOptions()
                .setBaseURL(Config.urlDaLoja())
                .setLocale("pt-BR"));
        contexto.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        pagina = contexto.newPage();
    }

    @AfterEach
    void fecharContexto() {
        if (contexto != null) {
            contexto.close();
        }
    }
}
