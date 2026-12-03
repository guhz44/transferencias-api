package br.com.exemplo.transferencias.service;

import br.com.exemplo.transferencias.domain.Conta;
import br.com.exemplo.transferencias.domain.ContaNaoEncontradaException;
import br.com.exemplo.transferencias.domain.Movimentacao;
import br.com.exemplo.transferencias.repository.ContaRepository;
import br.com.exemplo.transferencias.repository.MovimentacaoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContaService {

    private final ContaRepository contas;
    private final MovimentacaoRepository movimentacoes;

    public ContaService(ContaRepository contas, MovimentacaoRepository movimentacoes) {
        this.contas = contas;
        this.movimentacoes = movimentacoes;
    }

    @Transactional
    public Conta criar(String titular, BigDecimal saldoInicial) {
        return contas.save(new Conta(titular, saldoInicial.setScale(2, RoundingMode.HALF_UP)));
    }

    @Transactional(readOnly = true)
    public Conta buscar(UUID id) {
        return contas.findById(id).orElseThrow(() -> new ContaNaoEncontradaException(id));
    }

    @Transactional(readOnly = true)
    public List<Movimentacao> extrato(UUID id) {
        buscar(id);
        return movimentacoes.findByContaIdOrderByCriadoEmDesc(id);
    }
}
