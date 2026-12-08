package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.vastiny_projeto.Exception.ConflitoException;
import school.sptech.vastiny_projeto.Exception.NaoEncontradoException;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Repository.CategoriaRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoRepository;
import school.sptech.vastiny_projeto.entity.Categoria;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static school.sptech.vastiny_projeto.Fixtures.categoria;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProdutoRepository produtoRepository;
    @InjectMocks
    private CategoriaService service;

    @Test
    @DisplayName("getAll devolve todas as categorias do banco")
    void getAll() {
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria(1, "A"), categoria(2, "B")));
        assertThat(service.getAll()).hasSize(2);
    }

    @Test
    @DisplayName("getById devolve a categoria existente")
    void getByIdExistente() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "Baterias")));
        assertThat(service.getById(1).getNome()).isEqualTo("Baterias");
    }

    @Test
    @DisplayName("getById de categoria inexistente lança 404")
    void getByIdInexistente() {
        when(categoriaRepository.findById(9)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(9))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Categoria não encontrada.");
    }

    @Test
    @DisplayName("create salva a categoria com faixas válidas e nome novo")
    void createOk() {
        Categoria nova = categoria(null, "Baterias");
        when(categoriaRepository.existsByNomeIgnoreCase("Baterias")).thenReturn(false);
        when(categoriaRepository.save(nova)).thenReturn(categoria(1, "Baterias"));

        assertThat(service.create(nova).getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("create com nome já usado lança conflito")
    void createNomeRepetido() {
        when(categoriaRepository.existsByNomeIgnoreCase("Baterias")).thenReturn(true);
        assertThatThrownBy(() -> service.create(categoria(null, "Baterias")))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Categoria com este nome já existe.");
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("validarFaixas recusa Bom menor que Médio")
    void faixaBomMenorQueMedio() {
        Categoria c = new Categoria(null, "X", 1, 2, 10, 5);
        assertThatThrownBy(() -> service.validarFaixas(c))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("criterios.bom"));
    }

    @Test
    @DisplayName("validarFaixas recusa Médio menor que Ruim")
    void faixaMedioMenorQueRuim() {
        Categoria c = new Categoria(null, "X", 1, 8, 5, 10);
        assertThatThrownBy(() -> service.validarFaixas(c))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("criterios.medio"));
    }

    @Test
    @DisplayName("validarFaixas recusa Ruim menor que Crítico")
    void faixaRuimMenorQueCritico() {
        Categoria c = new Categoria(null, "X", 6, 5, 8, 10);
        assertThatThrownBy(() -> service.validarFaixas(c))
                .isInstanceOf(ValidacaoException.class)
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("criterios.ruim"));
    }

    @Test
    @DisplayName("validarFaixas aceita níveis iguais")
    void faixasIguais() {
        service.validarFaixas(new Categoria(null, "X", 5, 5, 5, 5));
    }

    @Test
    @DisplayName("update altera nome e níveis da categoria existente")
    void updateOk() {
        Categoria banco = categoria(1, "Antigo");
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(banco));
        when(categoriaRepository.existsByNomeIgnoreCaseAndIdNot("Novo", 1)).thenReturn(false);
        when(categoriaRepository.save(banco)).thenReturn(banco);

        Categoria resultado = service.update(1, new Categoria(null, "Novo", 1, 3, 6, 9));

        assertThat(resultado.getNome()).isEqualTo("Novo");
        assertThat(resultado.getNivelBom()).isEqualTo(9);
        assertThat(resultado.getNivelMedio()).isEqualTo(6);
        assertThat(resultado.getNivelRuim()).isEqualTo(3);
        assertThat(resultado.getNivelCritico()).isEqualTo(1);
    }

    @Test
    @DisplayName("update com nome de outra categoria lança conflito")
    void updateNomeRepetido() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "A")));
        when(categoriaRepository.existsByNomeIgnoreCaseAndIdNot("B", 1)).thenReturn(true);
        assertThatThrownBy(() -> service.update(1, categoria(null, "B")))
                .isInstanceOf(ConflitoException.class);
    }

    @Test
    @DisplayName("update de categoria inexistente lança 404")
    void updateInexistente() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(1, categoria(null, "B")))
                .isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    @DisplayName("delete apaga categoria sem produtos")
    void deleteOk() {
        Categoria c = categoria(1, "A");
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(c));
        when(produtoRepository.existsByCategoriaId(1)).thenReturn(false);

        service.delete(1);

        verify(categoriaRepository).delete(c);
    }

    @Test
    @DisplayName("delete de categoria com produtos lança conflito e não apaga")
    void deleteComProdutos() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria(1, "A")));
        when(produtoRepository.existsByCategoriaId(1)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1))
                .isInstanceOf(ConflitoException.class)
                .hasMessage("Esta categoria possui produtos e não pode ser excluída.");
        verify(categoriaRepository, never()).delete(any());
    }
}
