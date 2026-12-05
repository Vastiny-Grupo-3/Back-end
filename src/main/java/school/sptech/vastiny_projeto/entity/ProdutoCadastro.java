package school.sptech.vastiny_projeto.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class ProdutoCadastro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer produtoId;
    private String nome;
    private String categoria;
    private Integer quantidadeInicial;
    private BigDecimal valor;
    /** Lucro por unidade no preço de pessoa física (preço do consumidor − valor de compra). */
    private BigDecimal lucro;
    /** Lucro por unidade no preço de empresa (preço de empresa − valor de compra). */
    private BigDecimal lucroEmpresa;
    private LocalDate data;

    public ProdutoCadastro() {
    }

    public ProdutoCadastro(Integer id, Integer produtoId, String nome, String categoria, Integer quantidadeInicial, BigDecimal valor, BigDecimal lucro, BigDecimal lucroEmpresa, LocalDate data) {
        this.id = id;
        this.produtoId = produtoId;
        this.nome = nome;
        this.categoria = categoria;
        this.quantidadeInicial = quantidadeInicial;
        this.valor = valor;
        this.lucro = lucro;
        this.lucroEmpresa = lucroEmpresa;
        this.data = data;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Integer produtoId) {
        this.produtoId = produtoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Integer getQuantidadeInicial() {
        return quantidadeInicial;
    }

    public void setQuantidadeInicial(Integer quantidadeInicial) {
        this.quantidadeInicial = quantidadeInicial;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public BigDecimal getLucro() {
        return lucro;
    }

    public void setLucro(BigDecimal lucro) {
        this.lucro = lucro;
    }

    public BigDecimal getLucroEmpresa() {
        return lucroEmpresa;
    }

    public void setLucroEmpresa(BigDecimal lucroEmpresa) {
        this.lucroEmpresa = lucroEmpresa;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }
}
