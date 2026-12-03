package br.com.exemplo.transferencias.service;

import br.com.exemplo.transferencias.domain.*;
import br.com.exemplo.transferencias.repository.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Executa a movimentação financeira em uma única transação (débito, crédito e registro). */
@Component
public class RealizadorTransferencia {

    private final ContaRepository contas;
    private final MovimentacaoRepository movimentacoes;
    private final TransferenciaRepository transferencias;

    public RealizadorTransferencia(ContaRepository contas,
                                   MovimentacaoRepository movimentacoes,
                                   TransferenciaRepository transferencias) {
        this.contas = contas;
        this.movimentacoes = movimentacoes;
        this.transferencias = transferencias;
    }

    @Transactional
    public Transferencia executar(String idempotencyKey, UUID origemId, UUID destinoId, BigDecimal valor) {
        BigDecimal valorNormalizado = valor.setScale(2, RoundingMode.HALF_UP);

        Map<UUID, Conta> porId = contas.buscarParaAtualizacao(List.of(origemId, destinoId)).stream()
                .collect(Collectors.toMap(Conta::getId, Function.identity()));

        Conta origem = porId.get(origemId);
        if (origem == null) throw new ContaNaoEncontradaException(origemId);
        Conta destino = porId.get(destinoId);
        if (destino == null) throw new ContaNaoEncontradaException(destinoId);

        origem.debitar(valorNormalizado);
        destino.creditar(valorNormalizado);

        // saveAndFlush: se a chave de idempotência já existir (corrida), o erro estoura aqui, dentro da transação.
        Transferencia transferencia = transferencias.saveAndFlush(
                new Transferencia(idempotencyKey, origemId, destinoId, valorNormalizado));

        movimentacoes.save(new Movimentacao(origemId, TipoMovimentacao.DEBITO, valorNormalizado, transferencia.getId()));
        movimentacoes.save(new Movimentacao(destinoId, TipoMovimentacao.CREDITO, valorNormalizado, transferencia.getId()));
        return transferencia;
    }
}
