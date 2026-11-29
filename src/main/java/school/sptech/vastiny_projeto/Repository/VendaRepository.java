package school.sptech.vastiny_projeto.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.vastiny_projeto.Enums.StatusVenda;
import school.sptech.vastiny_projeto.entity.Venda;

import java.util.List;
import java.util.Optional;

public interface VendaRepository extends JpaRepository<Venda, Integer> {

    /** Vendas de um status já com itens, produtos e cliente (sem uma consulta por venda). */
    @EntityGraph(attributePaths = {"itens", "itens.produto", "cliente"})
    List<Venda> findByStatusOrderByIdAsc(StatusVenda status);

    @EntityGraph(attributePaths = {"itens", "itens.produto", "cliente"})
    List<Venda> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"itens", "itens.produto", "cliente"})
    Optional<Venda> findComItensById(Integer id);

    /** Lê a venda travando a linha até o fim da transação (alterações e finalização). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Venda v WHERE v.id = :id")
    Optional<Venda> buscarParaAtualizar(@Param("id") Integer id);

    @Query("SELECT COALESCE(MAX(v.numeroVenda), 0) FROM Venda v")
    Integer maiorNumero();

    @Modifying
    @Query("UPDATE Venda v SET v.cliente = null WHERE v.cliente.id = :clienteId")
    void desvincularCliente(@Param("clienteId") Integer clienteId);

    @Modifying
    @Query("UPDATE Venda v SET v.usuario = null WHERE v.usuario.id = :usuarioId")
    void desvincularUsuario(@Param("usuarioId") Integer usuarioId);
}
