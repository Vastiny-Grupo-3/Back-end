package school.sptech.vastiny_projeto.DTO.Venda;

import school.sptech.vastiny_projeto.Enums.TipoCliente;

import java.math.BigDecimal;

/**
 * Item da venda com os valores calculados: valorLinha = quantidade × preço; total = valorLinha − desconto;
 * lucro = quantidade × (preço − custo) − desconto. `imagem` e `estoqueDisponivel` vêm do produto atual.
 */
public record ItemVendaResponseDto(Integer produtoId,
                                   String codigo,
                                   String nome,
                                   Integer categoriaId,
                                   String categoria,
                                   String imagem,
                                   Integer estoqueDisponivel,
                                   Integer quantidade,
                                   TipoCliente tipoPreco,
                                   BigDecimal precoUnitario,
                                   BigDecimal custoUnitario,
                                   BigDecimal lucroUnitario,
                                   BigDecimal desconto,
                                   BigDecimal valorLinha,
                                   BigDecimal total,
                                   BigDecimal lucro) {
}
