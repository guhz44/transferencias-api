package br.com.exemplo.transferencias.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "movimentacoes")
public class Movimentacao {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID contaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimentacao tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private UUID transferenciaId;

    @Column(nullable = false)
    private Instant criadoEm;

    protected Movimentacao() { }

    public Movimentacao(UUID contaId, TipoMovimentacao tipo, BigDecimal valor, UUID transferenciaId) {
        this.id = UUID.randomUUID();
        this.contaId = contaId;
        this.tipo = tipo;
        this.valor = valor;
        this.transferenciaId = transferenciaId;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getContaId() { return contaId; }
    public TipoMovimentacao getTipo() { return tipo; }
    public BigDecimal getValor() { return valor; }
    public UUID getTransferenciaId() { return transferenciaId; }
    public Instant getCriadoEm() { return criadoEm; }
}
