package school.sptech.vastiny_projeto.DTO.Venda;

import school.sptech.vastiny_projeto.Enums.StatusVenda;
import school.sptech.vastiny_projeto.Enums.TipoCliente;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Venda (ou carrinho aberto). `numero` e `data` (finalização) são null enquanto ABERTA.
 * Totais: subtotal = Σ valorLinha; descontos = Σ desconto; valor = subtotal − descontos;
 * lucro = Σ lucro dos itens; quantidadeProdutos = Σ quantidade.
 */
public record VendaResponseDto(Integer id,
                               Integer numero,
                               StatusVenda status,
                               LocalDateTime dataCriacao,
                               LocalDateTime data,
                               Integer clienteId,
                               String clienteNome,
                               TipoCliente clienteTipo,
                               List<ItemVendaResponseDto> itens,
                               BigDecimal subtotal,
                               BigDecimal descontos,
                               BigDecimal valor,
                               BigDecimal lucro,
                               Integer quantidadeProdutos) {
}
