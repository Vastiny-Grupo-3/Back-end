package school.sptech.vastiny_projeto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import school.sptech.vastiny_projeto.DTO.Venda.ItemAdicionarRequestDto;
import school.sptech.vastiny_projeto.DTO.Venda.ItemAlterarRequestDto;
import school.sptech.vastiny_projeto.DTO.Venda.VendaRequestDto;
import school.sptech.vastiny_projeto.DTO.Venda.VendaResponseDto;
import school.sptech.vastiny_projeto.Enums.StatusVenda;
import school.sptech.vastiny_projeto.Mapper.VendaMapper;
import school.sptech.vastiny_projeto.Service.VendaService;
import school.sptech.vastiny_projeto.entity.Venda;

import java.util.List;

@Tag(name = "Vendas", description = "Carrinhos (vendas ABERTA) e vendas finalizadas")
@RestController
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @Operation(summary = "Listar vendas", description = "`status` opcional: ABERTA (carrinhos) ou FINALIZADA (histórico).")
    @GetMapping
    public ResponseEntity<List<VendaResponseDto>> listar(@RequestParam(required = false) StatusVenda status) {
        return ResponseEntity.ok(VendaMapper.toResponseList(this.vendaService.listar(status)));
    }

    @Operation(summary = "Buscar venda", description = "Venda ou carrinho com os itens e os totais calculados.")
    @GetMapping("/{id}")
    public ResponseEntity<VendaResponseDto> buscar(@PathVariable Integer id) {
        return ResponseEntity.ok(VendaMapper.toResponse(this.vendaService.buscar(id)));
    }

    @Operation(summary = "Abrir carrinho", description = "Corpo opcional `{ clienteId }`; sem cliente, os itens usam o preço do consumidor.")
    @PostMapping
    public ResponseEntity<VendaResponseDto> criar(@RequestBody(required = false) VendaRequestDto request,
                                                  Authentication authentication) {
        Integer clienteId = request == null ? null : request.getClienteId();
        Venda venda = this.vendaService.criar(clienteId, (Integer) authentication.getPrincipal());
        return ResponseEntity.status(201).body(VendaMapper.toResponse(venda));
    }

    @Operation(summary = "Trocar o cliente do carrinho", description = "`{ clienteId }` ou `{ clienteId: null }`. Os itens já no carrinho passam a usar o preço desse cliente; sem cliente, o preço do consumidor. O desconto informado é mantido; se passar do novo valor da linha, a cobrança usa o valor da linha até o preço permitir o desconto de novo.")
    @PutMapping("/{id}")
    public ResponseEntity<VendaResponseDto> trocarCliente(@PathVariable Integer id, @RequestBody VendaRequestDto request) {
        return ResponseEntity.ok(VendaMapper.toResponse(this.vendaService.trocarCliente(id, request.getClienteId())));
    }

    @Operation(summary = "Descartar carrinho", description = "Só para venda ABERTA; venda finalizada responde 409.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        this.vendaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Adicionar item", description = "Entra com quantidade 1, preço pelo tipo do cliente do carrinho.")
    @PostMapping("/{id}/itens")
    public ResponseEntity<VendaResponseDto> adicionarItem(@PathVariable Integer id,
                                                          @RequestBody @Valid ItemAdicionarRequestDto request) {
        Venda venda = this.vendaService.adicionarItem(id, request.getProdutoId());
        return ResponseEntity.status(201).body(VendaMapper.toResponse(venda));
    }

    @Operation(summary = "Alterar item", description = "`{ quantidade?, desconto? }`: quantidade de 1 até o estoque; desconto de 0 até o valor da linha.")
    @PutMapping("/{id}/itens/{produtoId}")
    public ResponseEntity<VendaResponseDto> alterarItem(@PathVariable Integer id,
                                                        @PathVariable Integer produtoId,
                                                        @RequestBody ItemAlterarRequestDto request) {
        Venda venda = this.vendaService.alterarItem(id, produtoId, request.getQuantidade(), request.getDesconto());
        return ResponseEntity.ok(VendaMapper.toResponse(venda));
    }

    @Operation(summary = "Remover item", description = "Tira o produto do carrinho.")
    @DeleteMapping("/{id}/itens/{produtoId}")
    public ResponseEntity<VendaResponseDto> removerItem(@PathVariable Integer id, @PathVariable Integer produtoId) {
        return ResponseEntity.ok(VendaMapper.toResponse(this.vendaService.removerItem(id, produtoId)));
    }

    @Operation(summary = "Finalizar venda", description = "Baixa o estoque de todos os itens e gera o número sequencial; falta de estoque responde 409 e nada muda.")
    @PostMapping("/{id}/finalizar")
    public ResponseEntity<VendaResponseDto> finalizar(@PathVariable Integer id, Authentication authentication) {
        Venda venda = this.vendaService.finalizar(id, (Integer) authentication.getPrincipal());
        return ResponseEntity.ok(VendaMapper.toResponse(venda));
    }
}
