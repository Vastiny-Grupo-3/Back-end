package school.sptech.vastiny_projeto.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.vastiny_projeto.Enums.StatusVenda;
import school.sptech.vastiny_projeto.Enums.TipoCliente;
import school.sptech.vastiny_projeto.Exception.ConflitoException;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Repository.ClienteRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoRepository;
import school.sptech.vastiny_projeto.Repository.SequenciaVendaRepository;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.Repository.VendaRepository;
import school.sptech.vastiny_projeto.entity.Cliente;
import school.sptech.vastiny_projeto.entity.ItemVenda;
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.SequenciaVenda;
import school.sptech.vastiny_projeto.entity.Venda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Carrinho e venda. O carrinho é uma venda ABERTA; finalizar baixa o estoque, gera o número
 * sequencial e a torna FINALIZADA. Uma venda finalizada não muda mais (409 a qualquer alteração).
 */
@Service
public class VendaService {

    private static final String FINALIZADA = "Esta venda já foi finalizada e não pode ser alterada.";

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final SequenciaVendaRepository sequenciaVendaRepository;
    private final EntityManager entityManager;

    public VendaService(VendaRepository vendaRepository,
                        ProdutoRepository produtoRepository,
                        ClienteRepository clienteRepository,
                        UsuarioRepository usuarioRepository,
                        SequenciaVendaRepository sequenciaVendaRepository,
                        EntityManager entityManager) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.sequenciaVendaRepository = sequenciaVendaRepository;
        this.entityManager = entityManager;
    }

    /** Vendas do status pedido (ABERTA = carrinhos; FINALIZADA = histórico); sem status, todas. */
    public List<Venda> listar(StatusVenda status) {
        return status == null
                ? this.vendaRepository.findAllByOrderByIdAsc()
                : this.vendaRepository.findByStatusOrderByIdAsc(status);
    }

    public Venda buscar(Integer id) {
        return this.vendaRepository.findComItensById(id)
                .orElseThrow(() -> new NaoEncontradoException("Venda não encontrada."));
    }

    /** Abre um carrinho, com ou sem cliente. */
    @Transactional
    public Venda criar(Integer clienteId, Integer usuarioId) {
        Venda venda = new Venda();
        venda.setStatus(StatusVenda.ABERTA);
        venda.setDataCriacao(LocalDateTime.now());
        definirCliente(venda, clienteId);
        venda.setUsuario(this.usuarioRepository.findById(usuarioId).orElse(null));
        return this.vendaRepository.save(venda);
    }

    /** Troca o cliente e atualiza o preço de cada item para o preço desse cliente. Sem cliente, usa o do consumidor. */
    @Transactional
    public Venda trocarCliente(Integer id, Integer clienteId) {
        Venda venda = aberta(id);
        definirCliente(venda, clienteId);
        atualizarPrecosDosItens(venda);
        return this.vendaRepository.save(venda);
    }

    /**
     * Adiciona o produto ao carrinho com quantidade 1. O preço é escolhido agora, pelo tipo do
     * cliente: EMPRESA paga o preço de empresa; pessoa física ou venda sem cliente, o do consumidor.
     */
    @Transactional
    public Venda adicionarItem(Integer id, Integer produtoId) {
        Venda venda = aberta(id);
        Produto produto = this.produtoRepository.buscarAtivo(produtoId)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));

        boolean jaEsta = venda.getItens().stream().anyMatch(item -> item.getProduto().getId().equals(produtoId));
        if (jaEsta) {
            throw new ConflitoException("produtoId", "Este produto já está no carrinho.");
        }
        if (produto.getQtdEstoque() == null || produto.getQtdEstoque() <= 0) {
            throw new ConflitoException("produtoId", "Produto sem estoque.");
        }

        boolean empresa = venda.getCliente() != null && venda.getCliente().getTipo() == TipoCliente.EMPRESA;
        ItemVenda item = new ItemVenda();
        item.setVenda(venda);
        item.setProduto(produto);
        item.setCodigo(produto.getCodigo1());
        item.setNome(produto.getDescricao());
        item.setCategoriaId(produto.getCategoria().getId());
        item.setCategoriaNome(produto.getCategoria().getNome());
        item.setQuantidade(1);
        item.setTipoPreco(empresa ? TipoCliente.EMPRESA : TipoCliente.PESSOA_FISICA);
        item.setPrecoUnitario(empresa ? produto.getPrecoEmpresa() : produto.getPrecoConsumidor());
        item.setCustoUnitario(produto.getValorCompra());
        item.setDesconto(BigDecimal.ZERO.setScale(2));
        venda.getItens().add(item);
        return this.vendaRepository.save(venda);
    }

    /**
     * Muda a quantidade e/ou o desconto de um item. Quantidade de 1 até o estoque atual; desconto de 0
     * até o valor da linha. Se a quantidade cair e o desconto passar do novo valor da linha, o desconto
     * é reduzido ao valor da linha.
     */
    @Transactional
    public Venda alterarItem(Integer id, Integer produtoId, Integer quantidade, BigDecimal desconto) {
        Venda venda = aberta(id);
        ItemVenda item = itemDoProduto(venda, produtoId);

        Map<String, String> erros = new LinkedHashMap<>();
        if (quantidade != null && quantidade < 1) {
            erros.put("quantidade", "Informe uma quantidade maior que zero.");
        }
        int novaQuantidade = quantidade == null || quantidade < 1 ? item.getQuantidade() : quantidade;
        BigDecimal valorLinha = item.getPrecoUnitario().multiply(BigDecimal.valueOf(novaQuantidade));
        if (desconto != null) {
            if (desconto.signum() < 0) {
                erros.put("desconto", "Informe um desconto válido.");
            } else if (desconto.compareTo(valorLinha) > 0) {
                erros.put("desconto", "O desconto não pode ser maior que o valor do item.");
            }
        }
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }

        Integer estoque = item.getProduto().getQtdEstoque();
        if (quantidade != null && quantidade > (estoque == null ? 0 : estoque)) {
            throw new ConflitoException("quantidade", "A quantidade não pode ser maior que o estoque disponível.");
        }

        item.setQuantidade(novaQuantidade);
        if (desconto != null) {
            item.setDesconto(desconto.setScale(2, RoundingMode.HALF_UP));
        }
        return this.vendaRepository.save(venda);
    }

    @Transactional
    public Venda removerItem(Integer id, Integer produtoId) {
        Venda venda = aberta(id);
        ItemVenda item = itemDoProduto(venda, produtoId);
        venda.getItens().remove(item);
        return this.vendaRepository.save(venda);
    }

    /** Descarta um carrinho. Venda finalizada não é excluída. */
    @Transactional
    public void excluir(Integer id) {
        Venda venda = aberta(id);
        this.vendaRepository.delete(venda);
    }

    /**
     * Finaliza a venda numa transação: trava os produtos, confere o estoque de todos os itens (409 com a
     * lista do que falta; nada é baixado), baixa as quantidades e atribui o próximo número sequencial.
     */
    @Transactional
    public Venda finalizar(Integer id, Integer usuarioId) {
        Venda venda = aberta(id);
        if (venda.getItens().isEmpty()) {
            throw new ConflitoException("itens", "Adicione pelo menos um produto ao carrinho.");
        }

        // Trava os produtos sempre na mesma ordem (por id) para duas finalizações não se bloquearem.
        List<ItemVenda> itens = new ArrayList<>(venda.getItens());
        itens.sort(Comparator.comparing(item -> item.getProduto().getId()));
        List<String> faltas = new ArrayList<>();
        for (ItemVenda item : itens) {
            // Relê o produto do banco já travado: o que veio com o carrinho pode estar desatualizado.
            Produto produto = item.getProduto();
            this.entityManager.refresh(produto, LockModeType.PESSIMISTIC_WRITE);
            int estoque = produto.getQtdEstoque() == null ? 0 : produto.getQtdEstoque();
            if (!Boolean.TRUE.equals(produto.getAtivo())) {
                faltas.add(item.getNome() + " (indisponível)");
            } else if (item.getQuantidade() > estoque) {
                faltas.add(item.getNome() + " (disponível: " + estoque + ")");
            }
        }
        if (!faltas.isEmpty()) {
            throw new ConflitoException("itens", "Estoque insuficiente para: " + String.join(", ", faltas) + ".");
        }

        for (ItemVenda item : itens) {
            Produto produto = item.getProduto();
            produto.setQtdEstoque(produto.getQtdEstoque() - item.getQuantidade());
            this.produtoRepository.save(produto);
            BigDecimal valorLinha = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
            if (item.getDesconto() != null && item.getDesconto().compareTo(valorLinha) > 0) {
                item.setDesconto(valorLinha.setScale(2, RoundingMode.HALF_UP));
            }
        }

        SequenciaVenda sequencia = this.sequenciaVendaRepository.buscarParaAtualizar(SequenciaVenda.ID_UNICO)
                .orElseGet(() -> new SequenciaVenda(SequenciaVenda.ID_UNICO, this.vendaRepository.maiorNumero()));
        sequencia.setUltimoNumero(sequencia.getUltimoNumero() + 1);
        this.sequenciaVendaRepository.save(sequencia);

        venda.setNumeroVenda(sequencia.getUltimoNumero());
        venda.setStatus(StatusVenda.FINALIZADA);
        venda.setDataFinalizacao(LocalDateTime.now());
        if (venda.getCliente() != null) {
            venda.setClienteNome(venda.getCliente().getNome());
        }
        if (venda.getUsuario() == null) {
            venda.setUsuario(this.usuarioRepository.findById(usuarioId).orElse(null));
        }
        return this.vendaRepository.save(venda);
    }

    /** Venda aberta, travada até o fim da transação; finalizada responde 409, inexistente 404. */
    private Venda aberta(Integer id) {
        Venda venda = this.vendaRepository.buscarParaAtualizar(id)
                .orElseThrow(() -> new NaoEncontradoException("Venda não encontrada."));
        if (venda.getStatus() != StatusVenda.ABERTA) {
            throw new ConflitoException("status", FINALIZADA);
        }
        return venda;
    }

    private ItemVenda itemDoProduto(Venda venda, Integer produtoId) {
        return venda.getItens().stream()
                .filter(item -> item.getProduto().getId().equals(produtoId))
                .findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Este produto não está no carrinho."));
    }

    private void definirCliente(Venda venda, Integer clienteId) {
        if (clienteId == null) {
            venda.setCliente(null);
            venda.setClienteNome(null);
            return;
        }
        Cliente cliente = this.clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ValidacaoException("Cliente não encontrado.", "clienteId"));
        venda.setCliente(cliente);
        venda.setClienteNome(cliente.getNome());
    }

    /**
     * Recalcula o preço de venda dos itens já no carrinho. O custo gravado no item não muda.
     * O desconto informado permanece. Se passar do novo valor da linha, a cobrança usa só até
     * esse valor e o desconto volta quando o preço couber de novo. Na finalização, o que passou
     * da linha é gravado no limite dela.
     */
    private void atualizarPrecosDosItens(Venda venda) {
        boolean empresa = venda.getCliente() != null && venda.getCliente().getTipo() == TipoCliente.EMPRESA;
        for (ItemVenda item : venda.getItens()) {
            Produto produto = item.getProduto();
            item.setTipoPreco(empresa ? TipoCliente.EMPRESA : TipoCliente.PESSOA_FISICA);
            BigDecimal preco = empresa ? produto.getPrecoEmpresa() : produto.getPrecoConsumidor();
            item.setPrecoUnitario(preco);
        }
    }
}
