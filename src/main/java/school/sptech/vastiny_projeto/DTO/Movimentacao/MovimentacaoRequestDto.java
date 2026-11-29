package school.sptech.vastiny_projeto.DTO.Movimentacao;

/** Corpo de POST /produtos/{id}/entradas e /saidas. A justificativa só é exigida na saída. */
public class MovimentacaoRequestDto {

    private Integer quantidade;

    private String justificativa;

    public MovimentacaoRequestDto() {
    }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}
