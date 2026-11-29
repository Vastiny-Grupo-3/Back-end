package school.sptech.vastiny_projeto.DTO.Venda;

import jakarta.validation.constraints.NotNull;

/** Corpo de POST /vendas/{id}/itens: o item entra com quantidade 1 e sem desconto. */
public class ItemAdicionarRequestDto {

    @NotNull(message = "Escolha um produto.")
    private Integer produtoId;

    public ItemAdicionarRequestDto() {
    }

    public Integer getProdutoId() { return produtoId; }
    public void setProdutoId(Integer produtoId) { this.produtoId = produtoId; }
}
