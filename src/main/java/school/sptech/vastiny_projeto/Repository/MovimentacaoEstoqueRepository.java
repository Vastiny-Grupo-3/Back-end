package school.sptech.vastiny_projeto.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;
import school.sptech.vastiny_projeto.entity.MovimentacaoEstoque;

import java.util.List;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Integer> {

    List<MovimentacaoEstoque> findAllByOrderByDataHoraDescIdDesc();

    List<MovimentacaoEstoque> findByTipoOrderByDataHoraDescIdDesc(TipoMovimentacao tipo);

    boolean existsByProdutoId(Integer produtoId);

    @Modifying
    @Query("UPDATE MovimentacaoEstoque m SET m.usuario = null WHERE m.usuario.id = :usuarioId")
    void desvincularUsuario(@Param("usuarioId") Integer usuarioId);
}
