package br.com.exemplo.transferencias.domain;

import java.util.UUID;

public class ContaNaoEncontradaException extends RuntimeException {
    public ContaNaoEncontradaException(UUID id) {
        super("Conta não encontrada: " + id);
    }
}
