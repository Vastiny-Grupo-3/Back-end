package school.sptech.vastiny_projeto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import school.sptech.vastiny_projeto.DTO.Movimentacao.MovimentacaoResponseDto;
import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;
import school.sptech.vastiny_projeto.Mapper.MovimentacaoMapper;
import school.sptech.vastiny_projeto.Service.EstoqueService;

import java.util.List;

@Tag(name = "Movimentações", description = "Histórico de entradas e saídas de estoque")
@RestController
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    private final EstoqueService estoqueService;

    public MovimentacaoController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @Operation(summary = "Listar movimentações", description = "Mais recentes primeiro. `tipo` opcional: ENTRADA ou SAIDA.")
    @GetMapping
    public ResponseEntity<List<MovimentacaoResponseDto>> listar(@RequestParam(required = false) TipoMovimentacao tipo) {
        return ResponseEntity.ok(MovimentacaoMapper.toResponseList(this.estoqueService.listar(tipo)));
    }
}
