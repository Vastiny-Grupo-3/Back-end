package school.sptech.vastiny_projeto.DTO.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface HistoricoClienteProjection {
    Integer getClienteId();
    String getNome();
    Long getQuantidadeVendas();
    BigDecimal getValorTotal();
    BigDecimal getLucroTotal();
    LocalDateTime getUltimaCompra();
}
