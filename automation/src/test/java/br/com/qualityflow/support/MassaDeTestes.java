package br.com.qualityflow.support;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Massa de testes da V1 (docs/test-cases/massa-de-testes-v1.md).
 *
 * <p>Dados fixos (M-01 a M-04) são preparados pelo {@code environment/test-data.sh}.
 * Dados dinâmicos usam o sufixo {@code {novo}}: data e hora da execução mais um contador,
 * para que execuções seguidas não colidam.</p>
 */
public final class MassaDeTestes {

    /** M-01: cliente que já existe na loja. */
    public static final String EMAIL_EXISTENTE = "cliente.existente@qualityflow.test";

    /** M-10: senha forte (pontuação 4 no medidor). */
    public static final String SENHA_FORTE = "Qf#Teste-2026!forte";

    /** M-12: senha fraca (pontuação 0 no medidor). */
    public static final String SENHA_FRACA = "123456";

    private static final String EXECUCAO =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    private static final AtomicInteger CONTADOR = new AtomicInteger();

    private MassaDeTestes() {
    }

    /** Valor do {@code {novo}}: único dentro e entre execuções. */
    public static String novo() {
        return EXECUCAO + CONTADOR.incrementAndGet();
    }

    public static String emailDeTeste(String prefixo, String novo) {
        return prefixo + "." + novo + "@qualityflow.test";
    }
}
