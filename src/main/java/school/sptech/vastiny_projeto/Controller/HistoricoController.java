package school.sptech.vastiny_projeto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import school.sptech.vastiny_projeto.DTO.Historico.HistoricoClienteDto;
import school.sptech.vastiny_projeto.Repository.ItemVendaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Tag(name = "Histórico", description = "Resumos para as abas do histórico")
@RestController
@RequestMapping("/historico")
public class HistoricoController {

    private final ItemVendaRepository itemVendaRepository;

    public HistoricoController(ItemVendaRepository itemVendaRepository) {
        this.itemVendaRepository = itemVendaRepository;
    }

    @Operation(summary = "Compras por cliente", description = "Clientes que já compraram: quantidade de vendas finalizadas, valor total e lucro total.")
    @GetMapping("/clientes")
    public ResponseEntity<List<HistoricoClienteDto>> clientes() {
        List<HistoricoClienteDto> lista = this.itemVendaRepository.historicoClientes().stream()
                .map(linha -> new HistoricoClienteDto(
                        linha.getClienteId(),
                        linha.getNome(),
                        linha.getQuantidadeVendas(),
                        dinheiro(linha.getValorTotal()),
                        dinheiro(linha.getLucroTotal()),
                        linha.getUltimaCompra()))
                .toList();
        return ResponseEntity.ok(lista);
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO.setScale(2) : valor.setScale(2, RoundingMode.HALF_UP);
    }
}
