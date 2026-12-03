package br.com.exemplo.transferencias.repository;

import br.com.exemplo.transferencias.domain.Conta;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContaRepository extends JpaRepository<Conta, UUID> {

    /** Lock pessimista em ordem de id: evita lost update e deadlock entre transferências cruzadas. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Conta c where c.id in :ids order by c.id")
    List<Conta> buscarParaAtualizacao(@Param("ids") Collection<UUID> ids);
}
