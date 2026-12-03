package br.com.exemplo.transferencias.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transferencias",
        uniqueConstraints = @UniqueConstraint(name = "uk_transferencia_idempotency", columnNames = "idempotencyKey"))
public class Transferencia {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String idempotencyKey;

    @Column(nullable = false)
    private UUID origemId;

    @Column(nullable = false)
    private UUID destinoId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private Instant criadoEm;

    protected Transferencia() { }

    public Transferencia(String idempotencyKey, UUID origemId, UUID destinoId, BigDecimal valor) {
        this.id = UUID.randomUUID();
        this.idempotencyKey = idempotencyKey;
        this.origemId = origemId;
        this.destinoId = destinoId;
        this.valor = valor;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public UUID getOrigemId() { return origemId; }
    public UUID getDestinoId() { return destinoId; }
    public BigDecimal getValor() { return valor; }
    public Instant getCriadoEm() { return criadoEm; }
}
