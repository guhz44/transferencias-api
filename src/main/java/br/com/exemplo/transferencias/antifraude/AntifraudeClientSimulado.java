package br.com.exemplo.transferencias.antifraude;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Simula um serviço externo. Com antifraude.simular-falha=true ele sempre falha,
 * o que permite demonstrar retry, circuit breaker e fallback.
 *
 * Ordem dos aspectos: Retry (externo) -> CircuitBreaker (interno). O fallback fica no Retry,
 * para só ser acionado depois de esgotadas as tentativas ou com o circuito aberto.
 */
@Component
public class AntifraudeClientSimulado implements AntifraudeClient {

    private static final Logger log = LoggerFactory.getLogger(AntifraudeClientSimulado.class);

    private final boolean simularFalha;
    private final BigDecimal limiteFallback;

    public AntifraudeClientSimulado(
            @Value("${antifraude.simular-falha:false}") boolean simularFalha,
            @Value("${antifraude.limite-fallback:5000.00}") BigDecimal limiteFallback) {
        this.simularFalha = simularFalha;
        this.limiteFallback = limiteFallback;
    }

    @Override
    @Retry(name = "antifraude", fallbackMethod = "aprovarFallback")
    @CircuitBreaker(name = "antifraude")
    public boolean aprovar(UUID origemId, UUID destinoId, BigDecimal valor) {
        if (simularFalha) {
            throw new AntifraudeIndisponivelException("serviço de antifraude fora do ar");
        }
        return true;
    }

    /** Degradação controlada: sem antifraude, só aprova valores abaixo do limite. */
    public boolean aprovarFallback(UUID origemId, UUID destinoId, BigDecimal valor, Throwable causa) {
        log.warn("Antifraude indisponível ({}). Aplicando fallback com limite {}", causa.getClass().getSimpleName(), limiteFallback);
        return valor.compareTo(limiteFallback) <= 0;
    }
}
