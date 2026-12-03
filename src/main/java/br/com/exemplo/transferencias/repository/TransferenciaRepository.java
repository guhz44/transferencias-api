package br.com.exemplo.transferencias.repository;

import br.com.exemplo.transferencias.domain.Transferencia;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferenciaRepository extends JpaRepository<Transferencia, UUID> {
    Optional<Transferencia> findByIdempotencyKey(String idempotencyKey);
}
