package school.sptech.vastiny_projeto.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import school.sptech.vastiny_projeto.entity.Usuario;
import school.sptech.vastiny_projeto.entity.Venda;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static school.sptech.vastiny_projeto.Fixtures.cliente;
import static school.sptech.vastiny_projeto.Fixtures.item;
import static school.sptech.vastiny_projeto.Fixtures.produto;
import static school.sptech.vastiny_projeto.Fixtures.vendaAberta;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;
    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private SequenciaVendaRepository sequenciaVendaRepository;
    @Mock
    private EntityManager entityManager;
    @InjectMocks
    private VendaService service;

    private Venda aberta(Venda venda) {
        when(vendaRepository.buscarParaAtualizar(venda.getId())).thenReturn(Optional.of(venda));
        return venda;
    }

    private void salvarDevolveArgumento() {
        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("listar sem status traz todas; com status, só as daquele status")
    void listar() {
        when(vendaRepository.findAllByOrderByIdAsc()).thenReturn(List.of(new Venda(), new Venda()));
        when(vendaRepository.findByStatusOrderByIdAsc(StatusVenda.ABERTA)).thenReturn(List.of(new Venda()));

        assertThat(service.listar(null)).hasSize(2);
        assertThat(service.listar(StatusVenda.ABERTA)).hasSize(1);
    }

    @Test
    @DisplayName("buscar devolve a venda com itens ou lança 404")
    void buscar() {
        when(vendaRepository.findComItensById(1)).thenReturn(Optional.of(vendaAberta(1)));
        when(vendaRepository.findComItensById(2)).thenReturn(Optional.empty());

        assertThat(service.buscar(1).getId()).isEqualTo(1);
        assertThatThrownBy(() -> service.buscar(2))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Venda não encontrada.");
    }

    @Test
    @DisplayName("criar abre um carrinho ABERTA com cliente e usuário")
    void criarComCliente() {
        Cliente c = cliente(3, TipoCliente.EMPRESA);
        Usuario u = new Usuario(1, "A", "a@a.com", "h", null);
        when(clienteRepository.findById(3)).thenReturn(Optional.of(c));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(u));
        salvarDevolveArgumento();

        Venda v = service.criar(3, 1);

        assertThat(v.getStatus()).isEqualTo(StatusVenda.ABERTA);
        assertThat(v.getDataCriacao()).isNotNull();
        assertThat(v.getCliente()).isSameAs(c);
        assertThat(v.getClienteNome()).isEqualTo(c.getNome());
        assertThat(v.getUsuario()).isSameAs(u);
    }

    @Test
    @DisplayName("criar sem cliente deixa cliente e nome nulos")
    void criarSemCliente() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());
        salvarDevolveArgumento();

        Venda v = service.criar(null, 1);

        assertThat(v.getCliente()).isNull();
        assertThat(v.getClienteNome()).isNull();
    }

    @Test
    @DisplayName("criar com cliente inexistente lança validação no campo clienteId")
    void criarClienteInexistente() {
        when(clienteRepository.findById(9)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.criar(9, 1))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("clienteId"));
    }

    @Test
    @DisplayName("adicionarItem para cliente EMPRESA usa o preço de empresa e quantidade 1")
    void adicionarItemEmpresa() {
        Venda v = aberta(vendaAberta(1));
        v.setCliente(cliente(2, TipoCliente.EMPRESA));
        Produto p = produto(5, 3);
        when(produtoRepository.buscarAtivo(5)).thenReturn(Optional.of(p));
        salvarDevolveArgumento();

        ItemVenda item = service.adicionarItem(1, 5).getItens().get(0);

        assertThat(item.getQuantidade()).isEqualTo(1);
        assertThat(item.getTipoPreco()).isEqualTo(TipoCliente.EMPRESA);
        assertThat(item.getPrecoUnitario()).isEqualByComparingTo("15.00");
        assertThat(item.getCustoUnitario()).isEqualByComparingTo("10.00");
        assertThat(item.getDesconto()).isEqualByComparingTo("0");
        assertThat(item.getCodigo()).isEqualTo("COD-5");
        assertThat(item.getCategoriaNome()).isEqualTo("Iluminação");
    }

    @Test
    @DisplayName("adicionarItem sem cliente ou com pessoa física usa o preço do consumidor")
    void adicionarItemConsumidor() {
        Venda semCliente = aberta(vendaAberta(1));
        Venda pf = aberta(vendaAberta(2));
        pf.setCliente(cliente(3, TipoCliente.PESSOA_FISICA));
        when(produtoRepository.buscarAtivo(5)).thenReturn(Optional.of(produto(5, 3)));
        salvarDevolveArgumento();

        assertThat(service.adicionarItem(1, 5).getItens().get(0).getPrecoUnitario()).isEqualByComparingTo("20.00");
        assertThat(service.adicionarItem(2, 5).getItens().get(0).getTipoPreco()).isEqualTo(TipoCliente.PESSOA_FISICA);
        assertThat(semCliente.getItens()).hasSize(1);
    }

    @Test
    @DisplayName("adicionarItem de produto já no carrinho lança conflito")
    void adicionarItemRepetido() {
        Venda v = aberta(vendaAberta(1));
        Produto p = produto(5, 3);
        item(v, p, 1, "20.00", "0");
        when(produtoRepository.buscarAtivo(5)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> service.adicionarItem(1, 5))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Este produto já está no carrinho.");
    }

    @Test
    @DisplayName("adicionarItem de produto sem estoque lança conflito")
    void adicionarItemSemEstoque() {
        aberta(vendaAberta(1));
        Produto zerado = produto(5, 0);
        Produto nulo = produto(6, 0);
        nulo.setQtdEstoque(null);
        when(produtoRepository.buscarAtivo(5)).thenReturn(Optional.of(zerado));
        when(produtoRepository.buscarAtivo(6)).thenReturn(Optional.of(nulo));

        assertThatThrownBy(() -> service.adicionarItem(1, 5)).hasMessage("Produto sem estoque.");
        assertThatThrownBy(() -> service.adicionarItem(1, 6)).hasMessage("Produto sem estoque.");
    }

    @Test
    @DisplayName("adicionarItem de produto inexistente lança 404")
    void adicionarItemProdutoInexistente() {
        aberta(vendaAberta(1));
        when(produtoRepository.buscarAtivo(5)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.adicionarItem(1, 5)).isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    @DisplayName("qualquer alteração em venda finalizada lança conflito; venda inexistente lança 404")
    void vendaFinalizadaOuInexistente() {
        Venda finalizada = vendaAberta(1);
        finalizada.setStatus(StatusVenda.FINALIZADA);
        when(vendaRepository.buscarParaAtualizar(1)).thenReturn(Optional.of(finalizada));
        when(vendaRepository.buscarParaAtualizar(2)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.adicionarItem(1, 5))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Esta venda já foi finalizada e não pode ser alterada.");
        assertThatThrownBy(() -> service.excluir(1)).isInstanceOf(ConflitoException.class);
        assertThatThrownBy(() -> service.finalizar(1, 1)).isInstanceOf(ConflitoException.class);
        assertThatThrownBy(() -> service.removerItem(2, 5)).isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    @DisplayName("trocarCliente para EMPRESA reprecifica os itens; o custo não muda")
    void trocarClienteParaEmpresa() {
        Venda v = aberta(vendaAberta(1));
        ItemVenda item = item(v, produto(5, 3), 2, "20.00", "1.00");
        when(clienteRepository.findById(2)).thenReturn(Optional.of(cliente(2, TipoCliente.EMPRESA)));
        salvarDevolveArgumento();

        service.trocarCliente(1, 2);

        assertThat(item.getTipoPreco()).isEqualTo(TipoCliente.EMPRESA);
        assertThat(item.getPrecoUnitario()).isEqualByComparingTo("15.00");
        assertThat(item.getCustoUnitario()).isEqualByComparingTo("10.00");
        assertThat(item.getDesconto()).isEqualByComparingTo("1.00");
    }

    @Test
    @DisplayName("trocarCliente para nenhum cliente volta ao preço do consumidor")
    void trocarClienteParaNenhum() {
        Venda v = aberta(vendaAberta(1));
        v.setCliente(cliente(2, TipoCliente.EMPRESA));
        ItemVenda item = item(v, produto(5, 3), 1, "15.00", "0");
        salvarDevolveArgumento();

        Venda r = service.trocarCliente(1, null);

        assertThat(r.getCliente()).isNull();
        assertThat(item.getPrecoUnitario()).isEqualByComparingTo("20.00");
        assertThat(item.getTipoPreco()).isEqualTo(TipoCliente.PESSOA_FISICA);
    }

    @Test
    @DisplayName("alterarItem muda quantidade e desconto (desconto com 2 casas)")
    void alterarItemOk() {
        Venda v = aberta(vendaAberta(1));
        ItemVenda item = item(v, produto(5, 10), 1, "20.00", "0");
        salvarDevolveArgumento();

        service.alterarItem(1, 5, 3, new BigDecimal("5.555"));

        assertThat(item.getQuantidade()).isEqualTo(3);
        assertThat(item.getDesconto()).isEqualTo(new BigDecimal("5.56"));
    }

    @Test
    @DisplayName("alterarItem só com desconto mantém a quantidade")
    void alterarItemSoDesconto() {
        Venda v = aberta(vendaAberta(1));
        ItemVenda item = item(v, produto(5, 10), 2, "20.00", "0");
        salvarDevolveArgumento();

        service.alterarItem(1, 5, null, new BigDecimal("40"));

        assertThat(item.getQuantidade()).isEqualTo(2);
        assertThat(item.getDesconto()).isEqualByComparingTo("40");
    }

    @Test
    @DisplayName("alterarItem só com quantidade mantém o desconto")
    void alterarItemSoQuantidade() {
        Venda v = aberta(vendaAberta(1));
        ItemVenda item = item(v, produto(5, 10), 2, "20.00", "3.00");
        salvarDevolveArgumento();

        service.alterarItem(1, 5, 4, null);

        assertThat(item.getQuantidade()).isEqualTo(4);
        assertThat(item.getDesconto()).isEqualByComparingTo("3.00");
    }

    @Test
    @DisplayName("alterarItem com quantidade menor que 1 e desconto negativo devolve os dois erros")
    void alterarItemInvalido() {
        Venda v = aberta(vendaAberta(1));
        item(v, produto(5, 10), 1, "20.00", "0");

        assertThatThrownBy(() -> service.alterarItem(1, 5, 0, new BigDecimal("-1")))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getErros())
                        .containsEntry("quantidade", "Informe uma quantidade maior que zero.")
                        .containsEntry("desconto", "Informe um desconto válido."));
    }

    @Test
    @DisplayName("alterarItem com desconto maior que o valor da linha lança validação")
    void alterarItemDescontoMaiorQueLinha() {
        Venda v = aberta(vendaAberta(1));
        item(v, produto(5, 10), 2, "20.00", "0");

        assertThatThrownBy(() -> service.alterarItem(1, 5, null, new BigDecimal("40.01")))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("O desconto não pode ser maior que o valor do item.");
    }

    @Test
    @DisplayName("alterarItem com quantidade acima do estoque lança conflito")
    void alterarItemAcimaDoEstoque() {
        Venda v = aberta(vendaAberta(1));
        item(v, produto(5, 2), 1, "20.00", "0");
        Produto semEstoque = produto(6, 0);
        semEstoque.setQtdEstoque(null);
        item(v, semEstoque, 1, "20.00", "0");

        assertThatThrownBy(() -> service.alterarItem(1, 5, 3, null))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("A quantidade não pode ser maior que o estoque disponível.");
        assertThatThrownBy(() -> service.alterarItem(1, 6, 1, null)).isInstanceOf(ConflitoException.class);
    }

    @Test
    @DisplayName("alterarItem de produto que não está no carrinho lança 404")
    void alterarItemForaDoCarrinho() {
        aberta(vendaAberta(1));
        assertThatThrownBy(() -> service.alterarItem(1, 5, 1, null))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Este produto não está no carrinho.");
    }

    @Test
    @DisplayName("removerItem tira o produto do carrinho")
    void removerItem() {
        Venda v = aberta(vendaAberta(1));
        item(v, produto(5, 10), 1, "20.00", "0");
        salvarDevolveArgumento();

        assertThat(service.removerItem(1, 5).getItens()).isEmpty();
    }

    @Test
    @DisplayName("excluir descarta o carrinho aberto")
    void excluir() {
        Venda v = aberta(vendaAberta(1));
        service.excluir(1);
        verify(vendaRepository).delete(v);
    }

    @Test
    @DisplayName("finalizar carrinho vazio lança conflito")
    void finalizarVazio() {
        aberta(vendaAberta(1));
        assertThatThrownBy(() -> service.finalizar(1, 1))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Adicione pelo menos um produto ao carrinho.");
    }

    @Test
    @DisplayName("finalizar baixa o estoque, gera o próximo número, guarda o cliente e limita o desconto à linha")
    void finalizarOk() {
        Venda v = aberta(vendaAberta(1));
        Cliente c = cliente(2, TipoCliente.PESSOA_FISICA);
        v.setCliente(c);
        Produto p1 = produto(7, 5);
        Produto p2 = produto(3, 4);
        ItemVenda i1 = item(v, p1, 2, "20.00", "0");
        ItemVenda i2 = item(v, p2, 1, "15.00", "99.00");
        Usuario u = new Usuario(1, "A", "a@a.com", "h", null);
        when(sequenciaVendaRepository.buscarParaAtualizar(SequenciaVenda.ID_UNICO))
                .thenReturn(Optional.of(new SequenciaVenda(SequenciaVenda.ID_UNICO, 41)));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(u));
        salvarDevolveArgumento();

        Venda r = service.finalizar(1, 1);

        assertThat(r.getStatus()).isEqualTo(StatusVenda.FINALIZADA);
        assertThat(r.getNumeroVenda()).isEqualTo(42);
        assertThat(r.getDataFinalizacao()).isNotNull();
        assertThat(r.getClienteNome()).isEqualTo(c.getNome());
        assertThat(r.getUsuario()).isSameAs(u);
        assertThat(p1.getQtdEstoque()).isEqualTo(3);
        assertThat(p2.getQtdEstoque()).isEqualTo(3);
        assertThat(i1.getDesconto()).isEqualByComparingTo("0");
        assertThat(i2.getDesconto()).isEqualTo(new BigDecimal("15.00"));
        verify(entityManager).refresh(p1, LockModeType.PESSIMISTIC_WRITE);
        verify(entityManager).refresh(p2, LockModeType.PESSIMISTIC_WRITE);
    }

    @Test
    @DisplayName("finalizar sem contador cria o contador a partir do maior número e mantém o usuário que abriu")
    void finalizarSemContador() {
        Venda v = aberta(vendaAberta(1));
        Usuario dono = new Usuario(5, "Dono", "d@d.com", "h", null);
        v.setUsuario(dono);
        item(v, produto(7, 5), 1, "20.00", "0");
        when(sequenciaVendaRepository.buscarParaAtualizar(SequenciaVenda.ID_UNICO)).thenReturn(Optional.empty());
        when(vendaRepository.maiorNumero()).thenReturn(63);
        salvarDevolveArgumento();

        Venda r = service.finalizar(1, 1);

        assertThat(r.getNumeroVenda()).isEqualTo(64);
        assertThat(r.getUsuario()).isSameAs(dono);
        assertThat(r.getClienteNome()).isNull();
        verify(usuarioRepository, never()).findById(any());
    }

    @Test
    @DisplayName("finalizar com falta de estoque ou produto desativado lança conflito listando tudo e não baixa nada")
    void finalizarComFaltas() {
        Venda v = aberta(vendaAberta(1));
        Produto pouco = produto(1, 1);
        Produto inativo = produto(2, 10);
        inativo.setAtivo(false);
        Produto nulo = produto(3, 0);
        nulo.setQtdEstoque(null);
        item(v, pouco, 2, "20.00", "0");
        item(v, inativo, 1, "20.00", "0");
        item(v, nulo, 1, "20.00", "0");

        assertThatThrownBy(() -> service.finalizar(1, 1))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining(pouco.getDescricao() + " (disponível: 1)")
                .hasMessageContaining(inativo.getDescricao() + " (indisponível)")
                .hasMessageContaining(nulo.getDescricao() + " (disponível: 0)");
        assertThat(pouco.getQtdEstoque()).isEqualTo(1);
        verify(produtoRepository, never()).save(any());
        verify(sequenciaVendaRepository, never()).save(any());
    }
}
