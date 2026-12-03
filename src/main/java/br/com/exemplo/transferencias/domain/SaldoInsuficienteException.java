package br.com.exemplo.transferencias.domain;

import java.util.UUID;

public class SaldoInsuficienteException extends RegraDeNegocioException {
    public SaldoInsuficienteException(UUID contaId) {
        super("Saldo insuficiente na conta " + contaId);
    }
}
