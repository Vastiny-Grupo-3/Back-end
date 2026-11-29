package school.sptech.vastiny_projeto.DTO.Historico;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Linha da aba "Clientes" do histórico. */
public record HistoricoClienteDto(Integer clienteId,
                                  String nome,
                                  Long quantidadeVendas,
                                  BigDecimal valorTotal,
                                  BigDecimal lucroTotal,
                                  LocalDateTime ultimaCompra) {
}
