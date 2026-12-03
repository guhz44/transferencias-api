package br.com.exemplo.transferencias.service;

import br.com.exemplo.transferencias.antifraude.AntifraudeClient;
import br.com.exemplo.transferencias.domain.RegraDeNegocioException;
import br.com.exemplo.transferencias.domain.Transferencia;
import br.com.exemplo.transferencias.domain.TransferenciaNegadaException;
import br.com.exemplo.transferencias.repository.TransferenciaRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Orquestra o caso de uso: idempotência -> validações -> antifraude -> execução transacional.
 * Não é transacional de propósito: a chamada externa ao antifraude fica fora da transação do banco.
 */
@Service
public class TransferenciaService {

    private static final Logger log = LoggerFactory.getLogger(TransferenciaService.class);

    public record Resultado(Transferencia transferencia, boolean nova) { }

    private final TransferenciaRepository transferencias;
    private final AntifraudeClient antifraude;
    private final RealizadorTransferencia realizador;

    public TransferenciaService(TransferenciaRepository transferencias,
                                AntifraudeClient antifraude,
                                RealizadorTransferencia realizador) {
        this.transferencias = transferencias;
        this.antifraude = antifraude;
        this.realizador = realizador;
    }

    public Resultado transferir(String idempotencyKey, UUID origemId, UUID destinoId, BigDecimal valor) {
        var existente = transferencias.findByIdempotencyKey(idempotencyKey);
        if (existente.isPresent()) {
            log.info("Requisição repetida com Idempotency-Key={}; devolvendo resultado anterior", idempotencyKey);
            return new Resultado(existente.get(), false);
        }

        if (origemId.equals(destinoId)) {
            throw new RegraDeNegocioException("Conta de origem e destino devem ser diferentes");
        }

        if (!antifraude.aprovar(origemId, destinoId, valor)) {
            throw new TransferenciaNegadaException("reprovada pela análise de antifraude");
        }

        try {
            Transferencia criada = realizador.executar(idempotencyKey, origemId, destinoId, valor);
            log.info("Transferência {} realizada: {} -> {} valor {}", criada.getId(), origemId, destinoId, valor);
            return new Resultado(criada, true);
        } catch (DataIntegrityViolationException corrida) {
            // Duas requisições com a mesma chave chegaram juntas: a outra venceu, devolvemos o resultado dela.
            return new Resultado(transferencias.findByIdempotencyKey(idempotencyKey).orElseThrow(() -> corrida), false);
        }
    }
}
