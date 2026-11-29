package school.sptech.vastiny_projeto.Repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.vastiny_projeto.DTO.projection.CategoriaVendidaProjection;
import school.sptech.vastiny_projeto.DTO.projection.HistoricoClienteProjection;
import school.sptech.vastiny_projeto.DTO.projection.ResumoVendasProjection;
import school.sptech.vastiny_projeto.DTO.projection.TopProdutoProjection;
import school.sptech.vastiny_projeto.entity.ItemVenda;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de vendas sobre os itens. Só contam vendas FINALIZADA, pelo dia da finalização.
 * Total do item = quantidade × preço − desconto; lucro = quantidade × (preço − custo) − desconto.
 * Categoria, código e nome são os gravados no item (os da época da venda).
 */
public interface ItemVendaRepository extends JpaRepository<ItemVenda, Integer> {

    boolean existsByProdutoId(Integer produtoId);

    /** Faturamento por categoria no período (todas as categorias, maior primeiro). */
    @Query("""
            SELECT i.categoriaNome AS categoria,
                   SUM(i.quantidade * i.precoUnitario - i.desconto) AS faturado
            FROM ItemVenda i JOIN i.venda v
            WHERE v.status = school.sptech.vastiny_projeto.Enums.StatusVenda.FINALIZADA
              AND v.dataFinalizacao >= :inicio AND v.dataFinalizacao < :fim
            GROUP BY i.categoriaNome
            ORDER BY SUM(i.quantidade * i.precoUnitario - i.desconto) DESC
            """)
    List<CategoriaVendidaProjection> categorias(@Param("inicio") LocalDateTime inicio,
                                                @Param("fim") LocalDateTime fim,
                                                Pageable pageable);

    /** Produtos mais vendidos (por quantidade) no período, com filtro opcional de categorias. */
    @Query("""
            SELECT MAX(i.codigo) AS codigo,
                   MAX(i.nome) AS nome,
                   MAX(i.categoriaNome) AS categoria,
                   SUM(i.quantidade) AS qtdVendida,
                   SUM(i.quantidade * i.precoUnitario - i.desconto) AS faturado,
                   SUM(i.quantidade * (i.precoUnitario - i.custoUnitario) - i.desconto) AS lucro
            FROM ItemVenda i JOIN i.venda v
            WHERE v.status = school.sptech.vastiny_projeto.Enums.StatusVenda.FINALIZADA
              AND v.dataFinalizacao >= :inicio AND v.dataFinalizacao < :fim
              AND (:filtrar = false OR i.categoriaId IN :ids)
            GROUP BY i.produto.id
            ORDER BY SUM(i.quantidade) DESC, SUM(i.quantidade * i.precoUnitario - i.desconto) DESC
            """)
    List<TopProdutoProjection> topProdutos(@Param("inicio") LocalDateTime inicio,
                                           @Param("fim") LocalDateTime fim,
                                           @Param("filtrar") boolean filtrar,
                                           @Param("ids") List<Integer> ids,
                                           Pageable pageable);

    /** Quantidade de vendas, faturamento e lucro do período, com filtro opcional de categorias. */
    @Query("""
            SELECT COUNT(DISTINCT v.id) AS totalVendas,
                   COALESCE(SUM(i.quantidade * i.precoUnitario - i.desconto), 0) AS faturamento,
                   COALESCE(SUM(i.quantidade * (i.precoUnitario - i.custoUnitario) - i.desconto), 0) AS lucro
            FROM ItemVenda i JOIN i.venda v
            WHERE v.status = school.sptech.vastiny_projeto.Enums.StatusVenda.FINALIZADA
              AND v.dataFinalizacao >= :inicio AND v.dataFinalizacao < :fim
              AND (:filtrar = false OR i.categoriaId IN :ids)
            """)
    ResumoVendasProjection resumo(@Param("inicio") LocalDateTime inicio,
                                  @Param("fim") LocalDateTime fim,
                                  @Param("filtrar") boolean filtrar,
                                  @Param("ids") List<Integer> ids);

    /** Compras por cliente (aba Clientes do histórico): só clientes que ainda existem e já compraram. */
    @Query("""
            SELECT c.id AS clienteId,
                   c.nome AS nome,
                   COUNT(DISTINCT v.id) AS quantidadeVendas,
                   SUM(i.quantidade * i.precoUnitario - i.desconto) AS valorTotal,
                   SUM(i.quantidade * (i.precoUnitario - i.custoUnitario) - i.desconto) AS lucroTotal,
                   MAX(v.dataFinalizacao) AS ultimaCompra
            FROM ItemVenda i JOIN i.venda v JOIN v.cliente c
            WHERE v.status = school.sptech.vastiny_projeto.Enums.StatusVenda.FINALIZADA
            GROUP BY c.id, c.nome
            ORDER BY c.nome
            """)
    List<HistoricoClienteProjection> historicoClientes();
}
