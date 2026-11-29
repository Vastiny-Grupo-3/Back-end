package school.sptech.vastiny_projeto.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;
import school.sptech.vastiny_projeto.Exception.ConflitoException;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Repository.MovimentacaoEstoqueRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoRepository;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.entity.MovimentacaoEstoque;
import school.sptech.vastiny_projeto.entity.Produto;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Entrada e saída de estoque. O produto é lido travado: duas saídas ao mesmo tempo esperam uma pela
 * outra e o estoque nunca fica negativo. Cada movimento grava antes, depois, nome e categoria da época.
 */
@Service
public class EstoqueService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public EstoqueService(ProdutoRepository produtoRepository,
                          MovimentacaoEstoqueRepository movimentacaoRepository,
                          UsuarioRepository usuarioRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<MovimentacaoEstoque> listar(TipoMovimentacao tipo) {
        return tipo == null
                ? this.movimentacaoRepository.findAllByOrderByDataHoraDescIdDesc()
                : this.movimentacaoRepository.findByTipoOrderByDataHoraDescIdDesc(tipo);
    }

    @Transactional
    public Produto registrarEntrada(Integer produtoId, Integer quantidade, Integer usuarioId) {
        Map<String, String> erros = new LinkedHashMap<>();
        validarQuantidade(quantidade, erros);
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
        Produto produto = travarProduto(produtoId);
        return movimentar(produto, TipoMovimentacao.ENTRADA, quantidade, null, usuarioId);
    }

    @Transactional
    public Produto registrarSaida(Integer produtoId, Integer quantidade, String justificativa, Integer usuarioId) {
        Map<String, String> erros = new LinkedHashMap<>();
        validarQuantidade(quantidade, erros);
        if (justificativa == null || justificativa.isBlank()) {
            erros.put("justificativa", "Informe uma justificativa.");
        }
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
        Produto produto = travarProduto(produtoId);
        if (quantidade > produto.getQtdEstoque()) {
            throw new ConflitoException("quantidade", "A quantidade não pode ser maior que o estoque disponível.");
        }
        return movimentar(produto, TipoMovimentacao.SAIDA, quantidade, justificativa.trim(), usuarioId);
    }

    private Produto movimentar(Produto produto, TipoMovimentacao tipo, int quantidade,
                               String justificativa, Integer usuarioId) {
        int antes = produto.getQtdEstoque() == null ? 0 : produto.getQtdEstoque();
        int depois = tipo == TipoMovimentacao.ENTRADA ? antes + quantidade : antes - quantidade;
        produto.setQtdEstoque(depois);
        Produto salvo = this.produtoRepository.save(produto);

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setTipo(tipo);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setQuantidadeAntes(antes);
        movimentacao.setQuantidadeDepois(depois);
        movimentacao.setJustificativa(justificativa);
        movimentacao.setNomeProduto(produto.getDescricao());
        movimentacao.setCategoriaNome(produto.getCategoria().getNome());
        movimentacao.setDataHora(LocalDateTime.now());
        movimentacao.setProduto(produto);
        movimentacao.setUsuario(this.usuarioRepository.findById(usuarioId).orElse(null));
        this.movimentacaoRepository.save(movimentacao);
        return salvo;
    }

    private Produto travarProduto(Integer produtoId) {
        Produto produto = this.produtoRepository.buscarParaAtualizar(produtoId)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new NaoEncontradoException("Produto não encontrado.");
        }
        return produto;
    }

    private void validarQuantidade(Integer quantidade, Map<String, String> erros) {
        if (quantidade == null || quantidade <= 0) {
            erros.put("quantidade", "Informe uma quantidade maior que zero.");
        }
    }
}
