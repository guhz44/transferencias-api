package br.com.exemplo.transferencias.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.exemplo.transferencias.domain.*;
import br.com.exemplo.transferencias.repository.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RealizadorTransferenciaTest {

    @Mock ContaRepository contas;
    @Mock MovimentacaoRepository movimentacoes;
    @Mock TransferenciaRepository transferencias;
    @InjectMocks RealizadorTransferencia realizador;

    @Test
    void debitaOrigemECreditaDestino() {
        var origem = new Conta("Ana", new BigDecimal("100.00"));
        var destino = new Conta("Beto", new BigDecimal("0.00"));
        when(contas.buscarParaAtualizacao(any())).thenReturn(List.of(origem, destino));
        when(transferencias.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        realizador.executar("k", origem.getId(), destino.getId(), new BigDecimal("40.00"));

        assertEquals(new BigDecimal("60.00"), origem.getSaldo());
        assertEquals(new BigDecimal("40.00"), destino.getSaldo());
        verify(movimentacoes, times(2)).save(any());
    }

    @Test
    void naoPermiteSaldoNegativo() {
        var origem = new Conta("Ana", new BigDecimal("10.00"));
        var destino = new Conta("Beto", new BigDecimal("0.00"));
        when(contas.buscarParaAtualizacao(any())).thenReturn(List.of(origem, destino));

        assertThrows(SaldoInsuficienteException.class,
                () -> realizador.executar("k", origem.getId(), destino.getId(), new BigDecimal("50.00")));

        assertEquals(new BigDecimal("10.00"), origem.getSaldo());
        verifyNoInteractions(movimentacoes);
    }

    @Test
    void falhaQuandoContaNaoExiste() {
        var origem = new Conta("Ana", new BigDecimal("10.00"));
        when(contas.buscarParaAtualizacao(any())).thenReturn(List.of(origem));

        assertThrows(ContaNaoEncontradaException.class,
                () -> realizador.executar("k", origem.getId(), UUID.randomUUID(), new BigDecimal("1.00")));
    }
}
