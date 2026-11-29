package school.sptech.vastiny_projeto.entity;

import jakarta.persistence.*;
import school.sptech.vastiny_projeto.Enums.TipoCliente;

import java.math.BigDecimal;

/**
 * Item de uma venda. Preço, custo, tipo de preço, código, nome e categoria são gravados quando o
 * item entra no carrinho (dados da época): mudar o produto ou o cliente depois não muda o item.
 */
@Entity
public class ItemVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fkVenda", nullable = false)
    private Venda venda;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fkProduto", nullable = false)
    private Produto produto;

    private String codigo;

    private String nome;

    /** Id da categoria da época, sem chave estrangeira (o histórico não depende da categoria existir). */
    private Integer categoriaId;

    private String categoriaNome;

    private Integer quantidade;

    /** Qual preço foi aplicado: PESSOA_FISICA (consumidor) ou EMPRESA. */
    @Enumerated(EnumType.STRING)
    private TipoCliente tipoPreco;

    private BigDecimal precoUnitario;

    private BigDecimal custoUnitario;

    private BigDecimal desconto = BigDecimal.ZERO;

    public ItemVenda() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Venda getVenda() { return venda; }
    public void setVenda(Venda venda) { this.venda = venda; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }

    public String getCategoriaNome() { return categoriaNome; }
    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public TipoCliente getTipoPreco() { return tipoPreco; }
    public void setTipoPreco(TipoCliente tipoPreco) { this.tipoPreco = tipoPreco; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }

    public BigDecimal getCustoUnitario() { return custoUnitario; }
    public void setCustoUnitario(BigDecimal custoUnitario) { this.custoUnitario = custoUnitario; }

    public BigDecimal getDesconto() { return desconto; }
    public void setDesconto(BigDecimal desconto) { this.desconto = desconto; }
}
