package school.sptech.vastiny_projeto.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.vastiny_projeto.entity.SequenciaVenda;

import java.util.Optional;

public interface SequenciaVendaRepository extends JpaRepository<SequenciaVenda, Integer> {

    /** Lê o contador travando a linha: outra finalização espera esta terminar. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SequenciaVenda s WHERE s.id = :id")
    Optional<SequenciaVenda> buscarParaAtualizar(@Param("id") Integer id);
}
