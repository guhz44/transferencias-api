package br.com.exemplo.transferencias.web;

import br.com.exemplo.transferencias.service.ContaService;
import br.com.exemplo.transferencias.web.Dtos.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contas")
public class ContaController {

    private final ContaService service;

    public ContaController(ContaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ContaResponse> criar(@Valid @RequestBody CriarContaRequest request) {
        var conta = service.criar(request.titular(), request.saldoInicial());
        return ResponseEntity.created(URI.create("/contas/" + conta.getId())).body(ContaResponse.de(conta));
    }

    @GetMapping("/{id}")
    public ContaResponse buscar(@PathVariable UUID id) {
        return ContaResponse.de(service.buscar(id));
    }

    @GetMapping("/{id}/extrato")
    public List<MovimentacaoResponse> extrato(@PathVariable UUID id) {
        return service.extrato(id).stream().map(MovimentacaoResponse::de).toList();
    }
}
