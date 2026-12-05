package school.sptech.vastiny_projeto.Mapper;

import school.sptech.vastiny_projeto.DTO.Venda.ItemVendaResponseDto;
import school.sptech.vastiny_projeto.DTO.Venda.VendaResponseDto;
import school.sptech.vastiny_projeto.entity.ItemVenda;
import school.sptech.vastiny_projeto.entity.Venda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Monta a resposta da venda calculando os totais a partir dos itens (2 casas, HALF_UP). */
public class VendaMapper {

    public static VendaResponseDto toResponse(Venda venda) {
        List<ItemVendaResponseDto> itens = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descontos = BigDecimal.ZERO;
        BigDecimal lucro = BigDecimal.ZERO;
        int quantidadeProdutos = 0;

        for (ItemVenda item : venda.getItens()) {
            ItemVendaResponseDto dto = toItemResponse(item);
            itens.add(dto);
            subtotal = subtotal.add(dto.valorLinha());
            descontos = descontos.add(dto.valorLinha().subtract(dto.total()));
            lucro = lucro.add(dto.lucro());
            quantidadeProdutos += dto.quantidade();
        }

        return new VendaResponseDto(
                venda.getId(),
                venda.getNumeroVenda(),
                venda.getStatus(),
                venda.getDataCriacao(),
                venda.getDataFinalizacao(),
                venda.getCliente() == null ? null : venda.getCliente().getId(),
                venda.getClienteNome(),
                venda.getCliente() == null ? null : venda.getCliente().getTipo(),
                itens,
                dinheiro(subtotal),
                dinheiro(descontos),
                dinheiro(subtotal.subtract(descontos)),
                dinheiro(lucro),
                quantidadeProdutos
        );
    }

    public static List<VendaResponseDto> toResponseList(List<Venda> vendas) {
        return vendas.stream().map(VendaMapper::toResponse).toList();
    }

    private static ItemVendaResponseDto toItemResponse(ItemVenda item) {
        BigDecimal quantidade = BigDecimal.valueOf(item.getQuantidade());
        BigDecimal preco = item.getPrecoUnitario();
        BigDecimal custo = item.getCustoUnitario();
        BigDecimal informado = item.getDesconto() == null ? BigDecimal.ZERO : item.getDesconto();
        BigDecimal valorLinha = quantidade.multiply(preco);
        BigDecimal desconto = informado.min(valorLinha);
        BigDecimal lucroUnitario = preco.subtract(custo);

        return new ItemVendaResponseDto(
                item.getProduto().getId(),
                item.getCodigo(),
                item.getNome(),
                item.getCategoriaId(),
                item.getCategoriaNome(),
                item.getProduto().getFoto(),
                item.getProduto().getQtdEstoque(),
                item.getQuantidade(),
                item.getTipoPreco(),
                dinheiro(preco),
                dinheiro(custo),
                dinheiro(lucroUnitario),
                dinheiro(informado),
                dinheiro(valorLinha),
                dinheiro(valorLinha.subtract(desconto)),
                dinheiro(quantidade.multiply(lucroUnitario).subtract(desconto))
        );
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
