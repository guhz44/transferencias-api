package br.com.exemplo.transferencias.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.exemplo.transferencias.antifraude.AntifraudeClient;
import br.com.exemplo.transferencias.domain.*;
import br.com.exemplo.transferencias.repository.TransferenciaRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock TransferenciaRepository transferencias;
    @Mock AntifraudeClient antifraude;
    @Mock RealizadorTransferencia realizador;
    @InjectMocks TransferenciaService service;

    private final UUID origem = UUID.randomUUID();
    private final UUID destino = UUID.randomUUID();
    private final BigDecimal valor = new BigDecimal("10.00");

    @Test
    void devolveResultadoAnteriorQuandoChaveDeIdempotenciaRepetida() {
        var existente = new Transferencia("k1", origem, destino, valor);
        when(transferencias.findByIdempotencyKey("k1")).thenReturn(Optional.of(existente));

        var resultado = service.transferir("k1", origem, destino, valor);

        assertFalse(resultado.nova());
        assertSame(existente, resultado.transferencia());
        verifyNoInteractions(antifraude, realizador);
    }

    @Test
    void rejeitaTransferenciaParaMesmaConta() {
        when(transferencias.findByIdempotencyKey("k2")).thenReturn(Optional.empty());

        assertThrows(RegraDeNegocioException.class, () -> service.transferir("k2", origem, origem, valor));
        verifyNoInteractions(antifraude, realizador);
    }

    @Test
    void negaQuandoAntifraudeReprova() {
        when(transferencias.findByIdempotencyKey("k3")).thenReturn(Optional.empty());
        when(antifraude.aprovar(any(), any(), any())).thenReturn(false);

        assertThrows(TransferenciaNegadaException.class, () -> service.transferir("k3", origem, destino, valor));
        verifyNoInteractions(realizador);
    }

    @Test
    void executaTransferenciaQuandoAprovada() {
        var criada = new Transferencia("k4", origem, destino, valor);
        when(transferencias.findByIdempotencyKey("k4")).thenReturn(Optional.empty());
        when(antifraude.aprovar(origem, destino, valor)).thenReturn(true);
        when(realizador.executar("k4", origem, destino, valor)).thenReturn(criada);

        var resultado = service.transferir("k4", origem, destino, valor);

        assertTrue(resultado.nova());
        assertSame(criada, resultado.transferencia());
    }
}
