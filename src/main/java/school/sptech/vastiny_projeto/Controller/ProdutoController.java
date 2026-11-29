package school.sptech.vastiny_projeto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import school.sptech.vastiny_projeto.DTO.Movimentacao.MovimentacaoRequestDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoCadastroResponseDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoRequestDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoResponseDto;
import school.sptech.vastiny_projeto.Mapper.ProdutoMapper;
import school.sptech.vastiny_projeto.Service.EstoqueService;
import school.sptech.vastiny_projeto.Service.ProdutoService;
import school.sptech.vastiny_projeto.entity.Produto;

import java.util.List;

@Tag(name = "Produtos", description = "Cadastro de produtos e movimentação de estoque")
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;

    public ProdutoController(ProdutoService produtoService, EstoqueService estoqueService) {
        this.produtoService = produtoService;
        this.estoqueService = estoqueService;
    }

    @Operation(summary = "Listar produtos", description = "Produtos ativos, em ordem de descrição.")
    @GetMapping
    public ResponseEntity<List<ProdutoResponseDto>> getAll() {
        List<Produto> produtos = this.produtoService.getAll();
        return ResponseEntity.status(200).body(ProdutoMapper.toResponseList(produtos));
    }

    @Operation(summary = "Histórico de cadastro", description = "Um registro por produto cadastrado, com os dados do momento do cadastro.")
    @GetMapping("/cadastros")
    public ResponseEntity<List<ProdutoCadastroResponseDto>> getCadastros() {
        return ResponseEntity.status(200).body(ProdutoMapper.toCadastroResponseList(this.produtoService.listarCadastros()));
    }

    @Operation(summary = "Buscar produto por ID", description = "Produto ativo; desativado ou inexistente responde 404.")
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDto> getById(@PathVariable Integer id) {
        Produto produto = this.produtoService.getById(id);
        return ResponseEntity.status(200).body(ProdutoMapper.toResponse(produto));
    }

    @Operation(summary = "Cadastrar produto", description = "De 1 a 4 códigos únicos, categoria, três valores, quantidade inicial e faixa própria opcional.")
    @PostMapping
    public ResponseEntity<ProdutoResponseDto> create(@RequestBody @Valid ProdutoRequestDto request) {
        Produto produto = this.produtoService.criar(request);
        return ResponseEntity.status(201).body(ProdutoMapper.toResponse(produto));
    }

    @Operation(summary = "Editar produto", description = "Mesmo corpo do cadastro; a quantidade é ignorada (muda só por entrada, saída e venda).")
    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDto> update(@PathVariable Integer id, @RequestBody @Valid ProdutoRequestDto request) {
        Produto produto = this.produtoService.atualizar(id, request);
        return ResponseEntity.status(200).body(ProdutoMapper.toResponse(produto));
    }

    @Operation(summary = "Excluir produto", description = "Apaga se nunca teve movimentação nem venda; senão só desativa.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        this.produtoService.excluir(id);
        return ResponseEntity.status(204).build();
    }

    @Operation(summary = "Dar entrada no estoque", description = "Soma a quantidade e registra a movimentação. Devolve o produto atualizado.")
    @PostMapping("/{id}/entradas")
    public ResponseEntity<ProdutoResponseDto> entrada(@PathVariable Integer id,
                                                      @RequestBody MovimentacaoRequestDto request,
                                                      Authentication authentication) {
        Integer usuarioId = (Integer) authentication.getPrincipal();
        Produto produto = this.estoqueService.registrarEntrada(id, request.getQuantidade(), usuarioId);
        return ResponseEntity.status(200).body(ProdutoMapper.toResponse(produto));
    }

    @Operation(summary = "Dar baixa no estoque", description = "Subtrai a quantidade (com justificativa obrigatória); nunca deixa o estoque negativo.")
    @PostMapping("/{id}/saidas")
    public ResponseEntity<ProdutoResponseDto> saida(@PathVariable Integer id,
                                                    @RequestBody MovimentacaoRequestDto request,
                                                    Authentication authentication) {
        Integer usuarioId = (Integer) authentication.getPrincipal();
        Produto produto = this.estoqueService.registrarSaida(id, request.getQuantidade(), request.getJustificativa(), usuarioId);
        return ResponseEntity.status(200).body(ProdutoMapper.toResponse(produto));
    }
}
