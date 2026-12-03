package br.com.exemplo.transferencias.antifraude;

import java.math.BigDecimal;
import java.util.UUID;

/** Porta para o serviço externo de antifraude (aqui simulado). */
public interface AntifraudeClient {
    boolean aprovar(UUID origemId, UUID destinoId, BigDecimal valor);
}
