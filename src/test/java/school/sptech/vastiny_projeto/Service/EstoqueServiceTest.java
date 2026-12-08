package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;
import school.sptech.vastiny_projeto.Exception.ConflitoException;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Repository.MovimentacaoEstoqueRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoRepository;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.entity.MovimentacaoEstoque;
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.Usuario;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static school.sptech.vastiny_projeto.Fixtures.produto;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @InjectMocks
    private EstoqueService service;

    @Test
    @DisplayName("listar sem tipo traz todas as movimentações; com tipo, só as daquele tipo")
    void listar() {
        when(movimentacaoRepository.findAllByOrderByDataHoraDescIdDesc()).thenReturn(List.of(new MovimentacaoEstoque(), new MovimentacaoEstoque()));
        when(movimentacaoRepository.findByTipoOrderByDataHoraDescIdDesc(TipoMovimentacao.SAIDA)).thenReturn(List.of(new MovimentacaoEstoque()));

        assertThat(service.listar(null)).hasSize(2);
        assertThat(service.listar(TipoMovimentacao.SAIDA)).hasSize(1);
    }

    @Test
    @DisplayName("entrada soma ao estoque e grava a movimentação com antes, depois, nome, categoria e usuário")
    void entradaOk() {
        Produto p = produto(1, 4);
        Usuario u = new Usuario(9, "Ana", "a@a.com", "h", null);
        when(produtoRepository.buscarParaAtualizar(1)).thenReturn(Optional.of(p));
        when(produtoRepository.save(p)).thenReturn(p);
        when(usuarioRepository.findById(9)).thenReturn(Optional.of(u));

        Produto r = service.registrarEntrada(1, 6, 9);

        assertThat(r.getQtdEstoque()).isEqualTo(10);
        ArgumentCaptor<MovimentacaoEstoque> mov = ArgumentCaptor.forClass(MovimentacaoEstoque.class);
        verify(movimentacaoRepository).save(mov.capture());
        assertThat(mov.getValue().getTipo()).isEqualTo(TipoMovimentacao.ENTRADA);
        assertThat(mov.getValue().getQuantidadeAntes()).isEqualTo(4);
        assertThat(mov.getValue().getQuantidadeDepois()).isEqualTo(10);
        assertThat(mov.getValue().getQuantidade()).isEqualTo(6);
        assertThat(mov.getValue().getJustificativa()).isNull();
        assertThat(mov.getValue().getNomeProduto()).isEqualTo(p.getDescricao());
        assertThat(mov.getValue().getCategoriaNome()).isEqualTo("Iluminação");
        assertThat(mov.getValue().getUsuario()).isSameAs(u);
        assertThat(mov.getValue().getDataHora()).isNotNull();
    }

    @Test
    @DisplayName("entrada em produto com estoque nulo começa do zero")
    void entradaEstoqueNulo() {
        Produto p = produto(1, 0);
        p.setQtdEstoque(null);
        when(produtoRepository.buscarParaAtualizar(1)).thenReturn(Optional.of(p));
        when(produtoRepository.save(p)).thenReturn(p);
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());

        assertThat(service.registrarEntrada(1, 3, 1).getQtdEstoque()).isEqualTo(3);
    }

    @Test
    @DisplayName("entrada com quantidade nula, zero ou negativa lança validação")
    void entradaQuantidadeInvalida() {
        for (Integer qtd : new Integer[]{null, 0, -2}) {
            assertThatThrownBy(() -> service.registrarEntrada(1, qtd, 1))
                    .isInstanceOf(ValidacaoException.class)
                    .hasMessage("Informe uma quantidade maior que zero.");
        }
        verify(produtoRepository, never()).buscarParaAtualizar(any());
    }

    @Test
    @DisplayName("entrada em produto inexistente ou desativado lança 404")
    void entradaProdutoInvalido() {
        Produto inativo = produto(2, 5);
        inativo.setAtivo(false);
        when(produtoRepository.buscarParaAtualizar(1)).thenReturn(Optional.empty());
        when(produtoRepository.buscarParaAtualizar(2)).thenReturn(Optional.of(inativo));

        assertThatThrownBy(() -> service.registrarEntrada(1, 1, 1)).isInstanceOf(NaoEncontradoException.class);
        assertThatThrownBy(() -> service.registrarEntrada(2, 1, 1)).isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    @DisplayName("saída subtrai do estoque e grava a justificativa sem espaços nas pontas")
    void saidaOk() {
        Produto p = produto(1, 10);
        when(produtoRepository.buscarParaAtualizar(1)).thenReturn(Optional.of(p));
        when(produtoRepository.save(p)).thenReturn(p);
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());

        Produto r = service.registrarSaida(1, 10, "  Avaria  ", 1);

        assertThat(r.getQtdEstoque()).isZero();
        ArgumentCaptor<MovimentacaoEstoque> mov = ArgumentCaptor.forClass(MovimentacaoEstoque.class);
        verify(movimentacaoRepository).save(mov.capture());
        assertThat(mov.getValue().getTipo()).isEqualTo(TipoMovimentacao.SAIDA);
        assertThat(mov.getValue().getJustificativa()).isEqualTo("Avaria");
        assertThat(mov.getValue().getUsuario()).isNull();
    }

    @Test
    @DisplayName("saída sem justificativa e sem quantidade junta os dois erros")
    void saidaSemDados() {
        assertThatThrownBy(() -> service.registrarSaida(1, 0, "  ", 1))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getErros())
                        .containsKeys("quantidade", "justificativa"));
    }

    @Test
    @DisplayName("saída com justificativa nula lança validação")
    void saidaJustificativaNula() {
        assertThatThrownBy(() -> service.registrarSaida(1, 1, null, 1))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Informe uma justificativa.");
    }

    @Test
    @DisplayName("saída maior que o estoque lança conflito e não altera nada")
    void saidaMaiorQueEstoque() {
        when(produtoRepository.buscarParaAtualizar(1)).thenReturn(Optional.of(produto(1, 2)));

        assertThatThrownBy(() -> service.registrarSaida(1, 3, "Venda balcão", 1))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("A quantidade não pode ser maior que o estoque disponível.");
        verify(produtoRepository, never()).save(any());
        verify(movimentacaoRepository, never()).save(any());
    }
}
