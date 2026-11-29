package school.sptech.vastiny_projeto.DTO.Venda;

/** Corpo de POST /vendas e PUT /vendas/{id}: o cliente do carrinho (null = venda sem cliente). */
public class VendaRequestDto {

    private Integer clienteId;

    public VendaRequestDto() {
    }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
}
