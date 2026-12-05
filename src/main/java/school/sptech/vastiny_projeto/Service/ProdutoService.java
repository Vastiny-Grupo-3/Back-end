package school.sptech.vastiny_projeto.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.vastiny_projeto.DTO.Categoria.CriteriosDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoRequestDto;
import school.sptech.vastiny_projeto.Exception.ConflitoException;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Repository.CategoriaRepository;
import school.sptech.vastiny_projeto.Repository.ItemVendaRepository;
import school.sptech.vastiny_projeto.Repository.MovimentacaoEstoqueRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoCadastroRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoRepository;
import school.sptech.vastiny_projeto.entity.Categoria;
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.ProdutoCadastro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProdutoService {

    private static final String PASTA_IMAGENS = "/uploads/produtos/";

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProdutoCadastroRepository produtoCadastroRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final ItemVendaRepository itemVendaRepository;

    public ProdutoService(ProdutoRepository produtoRepository,
                          CategoriaRepository categoriaRepository,
                          ProdutoCadastroRepository produtoCadastroRepository,
                          MovimentacaoEstoqueRepository movimentacaoRepository,
                          ItemVendaRepository itemVendaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.produtoCadastroRepository = produtoCadastroRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.itemVendaRepository = itemVendaRepository;
    }

    public List<Produto> getAll() {
        return this.produtoRepository.listarAtivos();
    }

    /** Produto ativo pelo id; desativado ou inexistente responde 404. */
    public Produto getById(Integer id) {
        return this.produtoRepository.buscarAtivo(id)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));
    }

    public List<ProdutoCadastro> listarCadastros() {
        return this.produtoCadastroRepository.findAllByOrderByIdAsc();
    }

    /** Cadastra o produto e grava o registro de "Cadastro de Produtos" na mesma transação. */
    @Transactional
    public Produto criar(ProdutoRequestDto dto) {
        if (dto.getQuantidade() == null) {
            throw new ValidacaoException("Informe a quantidade.", "quantidade");
        }
        Produto produto = new Produto();
        preencher(produto, dto, -1);
        produto.setQtdEstoque(dto.getQuantidade());
        produto.setAtivo(true);
        Produto salvo = this.produtoRepository.save(produto);

        ProdutoCadastro cadastro = new ProdutoCadastro(
                null,
                salvo.getId(),
                salvo.getDescricao(),
                salvo.getCategoria().getNome(),
                salvo.getQtdEstoque(),
                salvo.getPrecoConsumidor(),
                salvo.getPrecoConsumidor().subtract(salvo.getValorCompra()).setScale(2, RoundingMode.HALF_UP),
                salvo.getPrecoEmpresa().subtract(salvo.getValorCompra()).setScale(2, RoundingMode.HALF_UP),
                LocalDate.now()
        );
        this.produtoCadastroRepository.save(cadastro);
        return salvo;
    }

    /** Edita os dados do produto; a quantidade só muda por entrada, saída e venda. */
    @Transactional
    public Produto atualizar(Integer id, ProdutoRequestDto dto) {
        Produto produto = getById(id);
        preencher(produto, dto, id);
        return this.produtoRepository.save(produto);
    }

    /**
     * Apaga o produto de verdade se ele nunca teve movimentação nem venda; se já teve, só desativa
     * (o histórico continua válido). Nos dois casos ele some da lista e os códigos ficam livres.
     */
    @Transactional
    public void excluir(Integer id) {
        Produto produto = getById(id);
        boolean temHistorico = this.movimentacaoRepository.existsByProdutoId(id)
                || this.itemVendaRepository.existsByProdutoId(id);
        if (temHistorico) {
            produto.setAtivo(false);
            this.produtoRepository.save(produto);
        } else {
            this.produtoRepository.delete(produto);
        }
    }

    private void preencher(Produto produto, ProdutoRequestDto dto, Integer idIgnorado) {
        // Primeiro os erros de preenchimento (400); a conferência de código repetido (409) vem por último.
        List<String> codigos = normalizarCodigos(dto.getCodigos());

        Categoria categoria = this.categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ValidacaoException("Categoria não encontrada.", "categoriaId"));

        String imagem = dto.getImagem() == null || dto.getImagem().isBlank() ? null : dto.getImagem().trim();
        if (imagem != null && !imagem.startsWith(PASTA_IMAGENS)) {
            throw new ValidacaoException("Imagem inválida.", "imagem");
        }

        CriteriosDto faixa = dto.getFaixaPropria();
        if (faixa != null) {
            validarFaixa(faixa);
        }

        validarCodigos(codigos, idIgnorado);

        produto.setDescricao(dto.getDescricao().trim());
        produto.setCodigo1(codigos.get(0));
        produto.setCodigo2(codigos.size() > 1 ? codigos.get(1) : null);
        produto.setCodigo3(codigos.size() > 2 ? codigos.get(2) : null);
        produto.setCodigo4(codigos.size() > 3 ? codigos.get(3) : null);
        produto.setCategoria(categoria);
        produto.setFoto(imagem);
        produto.setValorCompra(dinheiro(dto.getValorCompra()));
        produto.setPrecoEmpresa(dinheiro(dto.getPrecoEmpresa()));
        produto.setPrecoConsumidor(dinheiro(dto.getPrecoConsumidor()));
        produto.setFaixaBom(faixa == null ? null : faixa.getBom());
        produto.setFaixaMedio(faixa == null ? null : faixa.getMedio());
        produto.setFaixaRuim(faixa == null ? null : faixa.getRuim());
        produto.setFaixaCritico(faixa == null ? null : faixa.getCritico());
    }

    /** Tira os espaços das pontas; código vazio não vale. */
    private List<String> normalizarCodigos(List<String> recebidos) {
        List<String> codigos = new ArrayList<>();
        for (String codigo : recebidos) {
            if (codigo == null || codigo.isBlank()) {
                throw new ValidacaoException("Informe de 1 a 4 códigos.", "codigos");
            }
            codigos.add(codigo.trim());
        }
        return codigos;
    }

    /** Nenhum código se repete dentro do produto nem em outro produto ativo (sem diferenciar maiúsculas). */
    private void validarCodigos(List<String> codigos, Integer idIgnorado) {
        Set<String> vistos = new HashSet<>();
        for (String codigo : codigos) {
            String chave = codigo.toLowerCase();
            if (!vistos.add(chave) || this.produtoRepository.codigoEmUso(chave, idIgnorado)) {
                throw new ConflitoException("codigos", "Este código já está em uso.");
            }
        }
    }

    private void validarFaixa(CriteriosDto faixa) {
        if (faixa.getBom() < faixa.getMedio()) {
            throw new ValidacaoException("O nível Bom deve ser maior ou igual ao Médio.", "faixaPropria.bom");
        }
        if (faixa.getMedio() < faixa.getRuim()) {
            throw new ValidacaoException("O nível Médio deve ser maior ou igual ao Ruim.", "faixaPropria.medio");
        }
        if (faixa.getRuim() < faixa.getCritico()) {
            throw new ValidacaoException("O nível Ruim deve ser maior ou igual ao Crítico.", "faixaPropria.ruim");
        }
    }

    private static BigDecimal dinheiro(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
