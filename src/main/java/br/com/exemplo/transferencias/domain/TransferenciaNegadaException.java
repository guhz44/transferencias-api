package br.com.exemplo.transferencias.domain;

public class TransferenciaNegadaException extends RegraDeNegocioException {
    public TransferenciaNegadaException(String motivo) {
        super("Transferência negada: " + motivo);
    }
}
