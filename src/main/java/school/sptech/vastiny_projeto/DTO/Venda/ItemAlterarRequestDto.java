package school.sptech.vastiny_projeto.DTO.Venda;

import java.math.BigDecimal;

/** Corpo de PUT /vendas/{id}/itens/{produtoId}: os dois campos são opcionais (só muda o que vier). */
public class ItemAlterarRequestDto {

    private Integer quantidade;

    private BigDecimal desconto;

    public ItemAlterarRequestDto() {
    }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public BigDecimal getDesconto() { return desconto; }
    public void setDesconto(BigDecimal desconto) { this.desconto = desconto; }
}
