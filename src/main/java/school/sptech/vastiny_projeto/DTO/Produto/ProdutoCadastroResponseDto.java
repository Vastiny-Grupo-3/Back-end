package school.sptech.vastiny_projeto.DTO.Produto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Linha da aba "Cadastro de Produtos" do histórico (GET /produtos/cadastros). */
public record ProdutoCadastroResponseDto(Integer id,
                                         Integer produtoId,
                                         String nome,
                                         String categoria,
                                         Integer quantidadeInicial,
                                         BigDecimal valor,
                                         BigDecimal lucro,
                                         BigDecimal lucroEmpresa,
                                         LocalDate data) {
}
