package school.sptech.vastiny_projeto.entity;

import jakarta.persistence.*;
import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;

import java.time.LocalDateTime;

/**
 * Entrada ou saída de estoque. Guarda o nome e a categoria do produto da época e o estoque antes e
 * depois, para o histórico não mudar quando o produto for editado.
 */
@Entity
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimentacao tipo;

    private Integer quantidade;

    private Integer quantidadeAntes;

    private Integer quantidadeDepois;

    private String justificativa;

    private String nomeProduto;

    private String categoriaNome;

    private LocalDateTime dataHora;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fkProduto", nullable = false)
    private Produto produto;

    /** Opcional: excluir a conta não apaga o histórico, só tira o vínculo. */
    @ManyToOne
    @JoinColumn(name = "fkUsuario")
    private Usuario usuario;

    public MovimentacaoEstoque() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public TipoMovimentacao getTipo() { return tipo; }
    public void setTipo(TipoMovimentacao tipo) { this.tipo = tipo; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public Integer getQuantidadeAntes() { return quantidadeAntes; }
    public void setQuantidadeAntes(Integer quantidadeAntes) { this.quantidadeAntes = quantidadeAntes; }

    public Integer getQuantidadeDepois() { return quantidadeDepois; }
    public void setQuantidadeDepois(Integer quantidadeDepois) { this.quantidadeDepois = quantidadeDepois; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public String getCategoriaNome() { return categoriaNome; }
    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
