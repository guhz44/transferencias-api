package br.com.exemplo.transferencias.antifraude;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AntifraudeClientSimuladoTest {

    private final AntifraudeClientSimulado client =
            new AntifraudeClientSimulado(true, new BigDecimal("5000.00"));
    private final Throwable causa = new AntifraudeIndisponivelException("fora do ar");

    @Test
    void fallbackAprovaValorAbaixoDoLimite() {
        assertTrue(client.aprovarFallback(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), causa));
    }

    @Test
    void fallbackNegaValorAcimaDoLimite() {
        assertFalse(client.aprovarFallback(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("5000.01"), causa));
    }

    @Test
    void clienteComFalhaSimuladaLancaExcecao() {
        assertThrows(AntifraudeIndisponivelException.class,
                () -> client.aprovar(UUID.randomUUID(), UUID.randomUUID(), BigDecimal.ONE));
    }
}
