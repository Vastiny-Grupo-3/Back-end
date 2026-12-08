package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.ProdutoCadastro;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static school.sptech.vastiny_projeto.Fixtures.categoria;
import static school.sptech.vastiny_projeto.Fixtures.produto;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProdutoCadastroRepository produtoCadastroRepository;
    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;
    @Mock
    private ItemVendaRepository itemVendaRepository;
    @InjectMocks
    private ProdutoService service;

    private ProdutoRequestDto dto(String... codigos) {
        ProdutoRequestDto dto = new ProdutoRequestDto();
        dto.setDescricao("  Bateria 60Ah  ");
        dto.setCodigos(new ArrayList<>(Arrays.asList(codigos)));
        dto.setCategoriaId(1);
        dto.setValorCompra(new BigDecimal("100"));
        dto.setPrecoEmpresa(new BigDecimal("150.5"));
        dto.setPrecoConsumidor(new BigDecimal("199.999"));
        dto.setQuantidade(8);
        return dto;
    }

    @Test
    @DisplayName("getAll devolve os produtos ativos")
    void getAll() {
        when(produtoRepository.listarAtivos()).thenReturn(List.of(produto(1, 5)));
        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    @DisplayName("getById devolve o produto ativo ou lança 404")
    void getById() {
        when(produtoRepository.buscarAtivo(1)).thenReturn(Optional.of(produto(1, 5)));
        when(produtoRepository.buscarAtivo(2)).thenReturn(Optional.empty());

        assertThat(service.getById(1).getId()).isEqualTo(1);
        assertThatThrownBy(() -> service.getById(2))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Produto não encontrado.");
    }

    @Test
    @DisplayName("listarCadastros devolve o histórico de cadastro")
    void listarCadastros() {
        when(produtoCadastroRepository.findAllByOrderByIdAsc()).thenReturn(List.of(new ProdutoCadastro()));
        assertThat(service.listarCadastros()).hasSize(1);
    }

    @Test
    @DisplayName("criar salva o produto (trim, 4 códigos, valores com 2 casas) e grava o cadastro com os lucros")
    void criarOk() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "Baterias")));
        when(produtoRepository.codigoEmUso(anyString(), eq(-1))).thenReturn(false);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> {
            Produto p = inv.getArgument(0);
            p.setId(7);
            return p;
        });
        ProdutoRequestDto dto = dto(" A1 ", "B2", "C3", "D4");
        dto.setImagem(" /uploads/produtos/x.png ");
        dto.setFaixaPropria(new CriteriosDto(10, 6, 3, 1));

        Produto salvo = service.criar(dto);

        assertThat(salvo.getDescricao()).isEqualTo("Bateria 60Ah");
        assertThat(salvo.getCodigo1()).isEqualTo("A1");
        assertThat(salvo.getCodigo4()).isEqualTo("D4");
        assertThat(salvo.getFoto()).isEqualTo("/uploads/produtos/x.png");
        assertThat(salvo.getPrecoEmpresa()).isEqualByComparingTo("150.50");
        assertThat(salvo.getPrecoConsumidor()).isEqualTo(new BigDecimal("200.00"));
        assertThat(salvo.getQtdEstoque()).isEqualTo(8);
        assertThat(salvo.getAtivo()).isTrue();
        assertThat(salvo.getFaixaBom()).isEqualTo(10);
        assertThat(salvo.getFaixaCritico()).isEqualTo(1);

        ArgumentCaptor<ProdutoCadastro> cadastro = ArgumentCaptor.forClass(ProdutoCadastro.class);
        verify(produtoCadastroRepository).save(cadastro.capture());
        assertThat(cadastro.getValue().getProdutoId()).isEqualTo(7);
        assertThat(cadastro.getValue().getQuantidadeInicial()).isEqualTo(8);
        assertThat(cadastro.getValue().getLucro()).isEqualTo(new BigDecimal("100.00"));
        assertThat(cadastro.getValue().getLucroEmpresa()).isEqualTo(new BigDecimal("50.50"));
        assertThat(cadastro.getValue().getCategoria()).isEqualTo("Baterias");
    }

    @Test
    @DisplayName("criar com um código só deixa os outros vazios e sem faixa própria")
    void criarUmCodigo() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "Baterias")));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));
        ProdutoRequestDto dto = dto("A1");
        dto.setImagem("   ");

        Produto salvo = service.criar(dto);

        assertThat(salvo.getCodigo2()).isNull();
        assertThat(salvo.getFoto()).isNull();
        assertThat(salvo.getFaixaBom()).isNull();
    }

    @Test
    @DisplayName("criar sem quantidade lança validação")
    void criarSemQuantidade() {
        ProdutoRequestDto dto = dto("A1");
        dto.setQuantidade(null);
        assertThatThrownBy(() -> service.criar(dto))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Informe a quantidade.");
    }

    @Test
    @DisplayName("criar com categoria inexistente lança validação no campo categoriaId")
    void criarCategoriaInexistente() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.criar(dto("A1")))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("categoriaId"));
    }

    @Test
    @DisplayName("criar com imagem fora da pasta de uploads lança validação")
    void criarImagemInvalida() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "B")));
        ProdutoRequestDto dto = dto("A1");
        dto.setImagem("http://site.com/foto.png");
        assertThatThrownBy(() -> service.criar(dto)).hasMessage("Imagem inválida.");
    }

    @Test
    @DisplayName("criar com código em branco lança validação")
    void criarCodigoEmBranco() {
        assertThatThrownBy(() -> service.criar(dto("A1", "  ")))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Informe de 1 a 4 códigos.");
    }

    @Test
    @DisplayName("criar com código nulo lança validação")
    void criarCodigoNulo() {
        assertThatThrownBy(() -> service.criar(dto("A1", null)))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    @DisplayName("criar com o mesmo código duas vezes (sem diferenciar maiúsculas) lança conflito")
    void criarCodigoRepetidoNoProduto() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "B")));
        assertThatThrownBy(() -> service.criar(dto("abc", "ABC")))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Este código já está em uso.");
        verify(produtoRepository, never()).save(any());
    }

    @Test
    @DisplayName("criar com código usado por outro produto ativo lança conflito")
    void criarCodigoDeOutroProduto() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "B")));
        when(produtoRepository.codigoEmUso("abc", -1)).thenReturn(true);
        assertThatThrownBy(() -> service.criar(dto("ABC"))).isInstanceOf(ConflitoException.class);
    }

    @Test
    @DisplayName("criar com faixa própria fora de ordem lança validação em cada nível")
    void criarFaixaInvalida() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "B")));

        ProdutoRequestDto bom = dto("A1");
        bom.setFaixaPropria(new CriteriosDto(1, 5, 0, 0));
        assertThatThrownBy(() -> service.criar(bom))
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("faixaPropria.bom"));

        ProdutoRequestDto medio = dto("A1");
        medio.setFaixaPropria(new CriteriosDto(9, 2, 5, 0));
        assertThatThrownBy(() -> service.criar(medio))
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("faixaPropria.medio"));

        ProdutoRequestDto ruim = dto("A1");
        ruim.setFaixaPropria(new CriteriosDto(9, 6, 2, 4));
        assertThatThrownBy(() -> service.criar(ruim))
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("faixaPropria.ruim"));
    }

    @Test
    @DisplayName("atualizar muda os dados mas não a quantidade, ignorando o próprio produto na conferência de códigos")
    void atualizar() {
        Produto existente = produto(3, 12);
        when(produtoRepository.buscarAtivo(3)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "B")));
        when(produtoRepository.codigoEmUso("novo", 3)).thenReturn(false);
        when(produtoRepository.save(existente)).thenReturn(existente);

        Produto r = service.atualizar(3, dto("NOVO"));

        assertThat(r.getCodigo1()).isEqualTo("NOVO");
        assertThat(r.getQtdEstoque()).isEqualTo(12);
    }

    @Test
    @DisplayName("excluir produto sem histórico apaga de verdade")
    void excluirSemHistorico() {
        Produto p = produto(1, 0);
        when(produtoRepository.buscarAtivo(1)).thenReturn(Optional.of(p));
        when(movimentacaoRepository.existsByProdutoId(1)).thenReturn(false);
        when(itemVendaRepository.existsByProdutoId(1)).thenReturn(false);

        service.excluir(1);

        verify(produtoRepository).delete(p);
        verify(produtoRepository, never()).save(any());
    }

    @Test
    @DisplayName("excluir produto com movimentação só desativa")
    void excluirComMovimentacao() {
        Produto p = produto(1, 0);
        when(produtoRepository.buscarAtivo(1)).thenReturn(Optional.of(p));
        when(movimentacaoRepository.existsByProdutoId(1)).thenReturn(true);

        service.excluir(1);

        assertThat(p.getAtivo()).isFalse();
        verify(produtoRepository).save(p);
        verify(produtoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("excluir produto que já foi vendido só desativa")
    void excluirComVenda() {
        Produto p = produto(1, 0);
        when(produtoRepository.buscarAtivo(1)).thenReturn(Optional.of(p));
        when(movimentacaoRepository.existsByProdutoId(1)).thenReturn(false);
        when(itemVendaRepository.existsByProdutoId(1)).thenReturn(true);

        service.excluir(1);

        assertThat(p.getAtivo()).isFalse();
    }

    @Test
    @DisplayName("excluir produto inexistente lança 404")
    void excluirInexistente() {
        when(produtoRepository.buscarAtivo(anyInt())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.excluir(5)).isInstanceOf(NaoEncontradoException.class);
    }
}
