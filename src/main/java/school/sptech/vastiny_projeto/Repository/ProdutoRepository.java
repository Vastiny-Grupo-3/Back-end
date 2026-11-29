package school.sptech.vastiny_projeto.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import school.sptech.vastiny_projeto.DTO.projection.EstoqueResumoProjection;
import school.sptech.vastiny_projeto.entity.Produto;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Integer> {

    /** Produtos ativos por nível de estoque; a faixa própria do produto vale mais que a da categoria. */
    @Query("""
            SELECT
              COALESCE(SUM(CASE WHEN p.qtdEstoque >= COALESCE(p.faixaBom, c.nivelBom) THEN 1 ELSE 0 END), 0L) AS bom,
              COALESCE(SUM(CASE WHEN p.qtdEstoque < COALESCE(p.faixaBom, c.nivelBom)
                                 AND p.qtdEstoque >= COALESCE(p.faixaMedio, c.nivelMedio) THEN 1 ELSE 0 END), 0L) AS medio,
              COALESCE(SUM(CASE WHEN p.qtdEstoque < COALESCE(p.faixaMedio, c.nivelMedio)
                                 AND p.qtdEstoque >= COALESCE(p.faixaRuim, c.nivelRuim) THEN 1 ELSE 0 END), 0L) AS ruim,
              COALESCE(SUM(CASE WHEN p.qtdEstoque < COALESCE(p.faixaRuim, c.nivelRuim) THEN 1 ELSE 0 END), 0L) AS critico
            FROM Produto p JOIN p.categoria c
            WHERE p.ativo = true
            """)
    EstoqueResumoProjection estoqueResumo();

    boolean existsByCategoriaId(Integer categoriaId);

    @Query("""
            SELECT p FROM Produto p JOIN FETCH p.categoria
            WHERE p.ativo = true ORDER BY p.descricao
            """)
    List<Produto> listarAtivos();

    @Query("SELECT p FROM Produto p JOIN FETCH p.categoria WHERE p.id = :id AND p.ativo = true")
    Optional<Produto> buscarAtivo(@Param("id") Integer id);

    /** Lê o produto travando a linha até o fim da transação (entrada, saída e finalização de venda). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Produto p WHERE p.id = :id")
    Optional<Produto> buscarParaAtualizar(@Param("id") Integer id);

    /** Algum produto ativo (fora o ignorado) já usa o código em qualquer das 4 colunas, sem diferenciar maiúsculas. */
    @Query("""
            SELECT COUNT(p) > 0 FROM Produto p
            WHERE p.ativo = true
              AND p.id <> :idIgnorado
              AND (LOWER(p.codigo1) = :codigo
                OR LOWER(p.codigo2) = :codigo
                OR LOWER(p.codigo3) = :codigo
                OR LOWER(p.codigo4) = :codigo)
            """)
    boolean codigoEmUso(@Param("codigo") String codigo, @Param("idIgnorado") Integer idIgnorado);
}
