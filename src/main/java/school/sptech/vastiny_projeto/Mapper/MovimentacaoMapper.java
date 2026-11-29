package school.sptech.vastiny_projeto.Mapper;

import school.sptech.vastiny_projeto.DTO.Movimentacao.MovimentacaoResponseDto;
import school.sptech.vastiny_projeto.entity.MovimentacaoEstoque;

import java.util.List;

public class MovimentacaoMapper {

    public static MovimentacaoResponseDto toResponse(MovimentacaoEstoque movimentacao) {
        return new MovimentacaoResponseDto(
                movimentacao.getId(),
                movimentacao.getTipo(),
                movimentacao.getProduto().getId(),
                movimentacao.getNomeProduto(),
                movimentacao.getCategoriaNome(),
                movimentacao.getQuantidadeAntes(),
                movimentacao.getQuantidadeDepois(),
                movimentacao.getQuantidade(),
                movimentacao.getJustificativa(),
                movimentacao.getDataHora() == null ? null : movimentacao.getDataHora().toLocalDate(),
                movimentacao.getDataHora()
        );
    }

    public static List<MovimentacaoResponseDto> toResponseList(List<MovimentacaoEstoque> movimentacoes) {
        return movimentacoes.stream().map(MovimentacaoMapper::toResponse).toList();
    }
}
