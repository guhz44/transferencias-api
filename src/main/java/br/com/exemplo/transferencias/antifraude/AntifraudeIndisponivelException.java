package br.com.exemplo.transferencias.antifraude;

public class AntifraudeIndisponivelException extends RuntimeException {
    public AntifraudeIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
