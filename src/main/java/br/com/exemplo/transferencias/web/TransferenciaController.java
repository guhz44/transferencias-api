package br.com.exemplo.transferencias.web;

import br.com.exemplo.transferencias.service.TransferenciaService;
import br.com.exemplo.transferencias.web.Dtos.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/transferencias")
public class TransferenciaController {

    private final TransferenciaService service;

    public TransferenciaController(TransferenciaService service) {
        this.service = service;
    }

    /** 201 na primeira chamada; 200 se a mesma Idempotency-Key for reenviada. */
    @PostMapping
    public ResponseEntity<TransferenciaResponse> transferir(
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
            @Valid @RequestBody TransferenciaRequest request) {

        var resultado = service.transferir(idempotencyKey, request.origemId(), request.destinoId(), request.valor());
        var corpo = TransferenciaResponse.de(resultado.transferencia());
        return ResponseEntity.status(resultado.nova() ? HttpStatus.CREATED : HttpStatus.OK).body(corpo);
    }
}
