package school.sptech.vastiny_projeto.DTO.Movimentacao;

import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Linha das abas Entrada e Saída do histórico. `nome` e `categoria` são os da época. */
public record MovimentacaoResponseDto(Integer id,
                                      TipoMovimentacao tipo,
                                      Integer produtoId,
                                      String nome,
                                      String categoria,
                                      Integer quantidadeAntes,
                                      Integer quantidadeDepois,
                                      Integer quantidade,
                                      String justificativa,
                                      LocalDate data,
                                      LocalDateTime dataHora) {
}
