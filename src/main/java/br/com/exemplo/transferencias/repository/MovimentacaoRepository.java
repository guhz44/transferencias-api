package br.com.exemplo.transferencias.repository;

import br.com.exemplo.transferencias.domain.Movimentacao;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, UUID> {
    List<Movimentacao> findByContaIdOrderByCriadoEmDesc(UUID contaId);
}
