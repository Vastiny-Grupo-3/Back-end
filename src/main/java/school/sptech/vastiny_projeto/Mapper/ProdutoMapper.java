package school.sptech.vastiny_projeto.Mapper;

import school.sptech.vastiny_projeto.DTO.Categoria.CriteriosDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoCadastroResponseDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoResponseDto;
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.ProdutoCadastro;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProdutoMapper {

    public static ProdutoResponseDto toResponse(Produto produto) {
        return new ProdutoResponseDto(
                produto.getId(),
                codigos(produto),
                produto.getDescricao(),
                produto.getCategoria().getId(),
                produto.getFoto(),
                produto.getValorCompra(),
                produto.getPrecoEmpresa(),
                produto.getPrecoConsumidor(),
                produto.getQtdEstoque() == null ? 0 : produto.getQtdEstoque(),
                faixaPropria(produto)
        );
    }

    public static List<ProdutoResponseDto> toResponseList(List<Produto> produtos) {
        List<ProdutoResponseDto> dtoList = new ArrayList<>();
        for (Produto produto : produtos) {
            dtoList.add(toResponse(produto));
        }
        return dtoList;
    }

    public static ProdutoCadastroResponseDto toCadastroResponse(ProdutoCadastro cadastro) {
        return new ProdutoCadastroResponseDto(
                cadastro.getId(),
                cadastro.getProdutoId(),
                cadastro.getNome(),
                cadastro.getCategoria(),
                cadastro.getQuantidadeInicial(),
                cadastro.getValor(),
                cadastro.getLucro(),
                cadastro.getLucroEmpresa(),
                cadastro.getData()
        );
    }

    public static List<ProdutoCadastroResponseDto> toCadastroResponseList(List<ProdutoCadastro> cadastros) {
        return cadastros.stream().map(ProdutoMapper::toCadastroResponse).toList();
    }

    /** Códigos preenchidos, na ordem (o primeiro é o principal). */
    private static List<String> codigos(Produto produto) {
        List<String> codigos = new ArrayList<>();
        for (String codigo : Arrays.asList(produto.getCodigo1(), produto.getCodigo2(),
                                           produto.getCodigo3(), produto.getCodigo4())) {
            if (codigo != null && !codigo.isBlank()) {
                codigos.add(codigo.trim());
            }
        }
        return codigos;
    }

    /** Faixa própria do produto, ou null quando ele usa a faixa da categoria. */
    private static CriteriosDto faixaPropria(Produto produto) {
        if (produto.getFaixaBom() == null) {
            return null;
        }
        return new CriteriosDto(produto.getFaixaBom(), produto.getFaixaMedio(),
                                produto.getFaixaRuim(), produto.getFaixaCritico());
    }
}
