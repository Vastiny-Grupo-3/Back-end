package school.sptech.vastiny_projeto.DTO.Produto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.sptech.vastiny_projeto.DTO.Categoria.CriteriosDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Corpo de POST e PUT /produtos. `quantidade` só vale no cadastro (no PUT é ignorada);
 * `imagem` e `faixaPropria` são opcionais (null = sem imagem / usa a faixa da categoria).
 */
public class ProdutoRequestDto {

    @NotBlank(message = "Informe o nome do produto.")
    private String descricao;

    @NotNull(message = "Informe de 1 a 4 códigos.")
    @Size(min = 1, max = 4, message = "Informe de 1 a 4 códigos.")
    private List<String> codigos;

    @NotNull(message = "Escolha uma categoria.")
    private Integer categoriaId;

    private String imagem;

    @NotNull(message = "Informe um valor válido.")
    @DecimalMin(value = "0.00", message = "Informe um valor válido.")
    @Digits(integer = 10, fraction = 2, message = "Informe um valor válido.")
    private BigDecimal valorCompra;

    @NotNull(message = "Informe um valor válido.")
    @DecimalMin(value = "0.00", message = "Informe um valor válido.")
    @Digits(integer = 10, fraction = 2, message = "Informe um valor válido.")
    private BigDecimal precoEmpresa;

    @NotNull(message = "Informe um valor válido.")
    @DecimalMin(value = "0.00", message = "Informe um valor válido.")
    @Digits(integer = 10, fraction = 2, message = "Informe um valor válido.")
    private BigDecimal precoConsumidor;

    @Min(value = 0, message = "Informe a quantidade.")
    private Integer quantidade;

    @Valid
    private CriteriosDto faixaPropria;

    public ProdutoRequestDto() {
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public List<String> getCodigos() { return codigos; }
    public void setCodigos(List<String> codigos) { this.codigos = codigos; }

    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }

    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }

    public BigDecimal getValorCompra() { return valorCompra; }
    public void setValorCompra(BigDecimal valorCompra) { this.valorCompra = valorCompra; }

    public BigDecimal getPrecoEmpresa() { return precoEmpresa; }
    public void setPrecoEmpresa(BigDecimal precoEmpresa) { this.precoEmpresa = precoEmpresa; }

    public BigDecimal getPrecoConsumidor() { return precoConsumidor; }
    public void setPrecoConsumidor(BigDecimal precoConsumidor) { this.precoConsumidor = precoConsumidor; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public CriteriosDto getFaixaPropria() { return faixaPropria; }
    public void setFaixaPropria(CriteriosDto faixaPropria) { this.faixaPropria = faixaPropria; }
}
