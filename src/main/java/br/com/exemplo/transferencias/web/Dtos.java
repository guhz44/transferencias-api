package br.com.exemplo.transferencias.web;

import br.com.exemplo.transferencias.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class Dtos {

    private Dtos() { }

    public record CriarContaRequest(
            @NotBlank String titular,
            @NotNull @PositiveOrZero BigDecimal saldoInicial) { }

    public record ContaResponse(UUID id, String titular, BigDecimal saldo) {
        static ContaResponse de(Conta c) {
            return new ContaResponse(c.getId(), c.getTitular(), c.getSaldo());
        }
    }

    public record TransferenciaRequest(
            @NotNull UUID origemId,
            @NotNull UUID destinoId,
            @NotNull @DecimalMin(value = "0.01") BigDecimal valor) { }

    public record TransferenciaResponse(UUID id, UUID origemId, UUID destinoId, BigDecimal valor, Instant criadoEm) {
        static TransferenciaResponse de(Transferencia t) {
            return new TransferenciaResponse(t.getId(), t.getOrigemId(), t.getDestinoId(), t.getValor(), t.getCriadoEm());
        }
    }

    public record MovimentacaoResponse(UUID id, TipoMovimentacao tipo, BigDecimal valor, UUID transferenciaId, Instant criadoEm) {
        static MovimentacaoResponse de(Movimentacao m) {
            return new MovimentacaoResponse(m.getId(), m.getTipo(), m.getValor(), m.getTransferenciaId(), m.getCriadoEm());
        }
    }
}
