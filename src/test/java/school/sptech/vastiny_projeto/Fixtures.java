package school.sptech.vastiny_projeto;

import school.sptech.vastiny_projeto.Enums.StatusVenda;
import school.sptech.vastiny_projeto.Enums.TipoCliente;
import school.sptech.vastiny_projeto.entity.Categoria;
import school.sptech.vastiny_projeto.entity.Cliente;
import school.sptech.vastiny_projeto.entity.ItemVenda;
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.Venda;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Objetos prontos para os testes unitários (não acessa banco). */
public final class Fixtures {

    private Fixtures() {
    }

    public static Categoria categoria(Integer id, String nome) {
        return new Categoria(id, nome, 2, 5, 10, 20);
    }

    public static Produto produto(Integer id, int estoque) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setDescricao("Lâmpada H4 " + id);
        produto.setCodigo1("COD-" + id);
        produto.setCategoria(categoria(1, "Iluminação"));
        produto.setQtdEstoque(estoque);
        produto.setValorCompra(new BigDecimal("10.00"));
        produto.setPrecoEmpresa(new BigDecimal("15.00"));
        produto.setPrecoConsumidor(new BigDecimal("20.00"));
        produto.setAtivo(true);
        return produto;
    }

    public static Cliente cliente(Integer id, TipoCliente tipo) {
        return new Cliente(id, "Cliente " + id, "(11) 99999-0000", "", tipo, LocalDateTime.now());
    }

    public static Venda vendaAberta(Integer id) {
        Venda venda = new Venda();
        venda.setId(id);
        venda.setStatus(StatusVenda.ABERTA);
        venda.setDataCriacao(LocalDateTime.now());
        return venda;
    }

    public static ItemVenda item(Venda venda, Produto produto, int quantidade, String preco, String desconto) {
        ItemVenda item = new ItemVenda();
        item.setVenda(venda);
        item.setProduto(produto);
        item.setCodigo(produto.getCodigo1());
        item.setNome(produto.getDescricao());
        item.setCategoriaId(produto.getCategoria().getId());
        item.setCategoriaNome(produto.getCategoria().getNome());
        item.setQuantidade(quantidade);
        item.setTipoPreco(TipoCliente.PESSOA_FISICA);
        item.setPrecoUnitario(new BigDecimal(preco));
        item.setCustoUnitario(produto.getValorCompra());
        item.setDesconto(new BigDecimal(desconto));
        venda.getItens().add(item);
        return item;
    }
}
