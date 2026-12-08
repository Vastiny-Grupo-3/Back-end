package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import school.sptech.vastiny_projeto.DTO.Dashboard.DashboardDTO;
import school.sptech.vastiny_projeto.DTO.Dashboard.VendasDTO;
import school.sptech.vastiny_projeto.DTO.projection.EstoqueResumoProjection;
import school.sptech.vastiny_projeto.DTO.projection.ResumoVendasProjection;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;
import school.sptech.vastiny_projeto.Mapper.DashboardMapper;
import school.sptech.vastiny_projeto.Repository.ItemVendaRepository;
import school.sptech.vastiny_projeto.Repository.ProdutoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private ItemVendaRepository itemVendaRepository;
    @Mock
    private ProdutoRepository produtoRepository;

    private DashboardService service() {
        return new DashboardService(itemVendaRepository, produtoRepository, new DashboardMapper());
    }

    private ResumoVendasProjection resumo(long total, String faturamento) {
        ResumoVendasProjection r = mock(ResumoVendasProjection.class);
        when(r.getTotalVendas()).thenReturn(total);
        when(r.getFaturamento()).thenReturn(new BigDecimal(faturamento));
        when(r.getLucro()).thenReturn(new BigDecimal("10"));
        return r;
    }

    @Test
    @DisplayName("data inicial depois da final lança validação e não consulta o banco")
    void periodoInvalido() {
        assertThatThrownBy(() -> service().montarVendas(LocalDate.of(2026, 5, 2), LocalDate.of(2026, 5, 1), null))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("A data inicial não pode ser maior que a data final.");
        verifyNoInteractions(itemVendaRepository);
    }

    @Test
    @DisplayName("sem filtro de categorias consulta com filtrar=false e o período inclui o dia final inteiro")
    void semFiltro() {
        LocalDate dia = LocalDate.of(2026, 10, 1);
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fim = dia.plusDays(1).atStartOfDay();
        ResumoVendasProjection r = resumo(4, "100.00");
        when(itemVendaRepository.resumo(inicio, fim, false, List.of(-1))).thenReturn(r);
        when(itemVendaRepository.categorias(inicio, fim, PageRequest.of(0, 6))).thenReturn(List.of());
        when(itemVendaRepository.topProdutos(inicio, fim, false, List.of(-1), PageRequest.of(0, 10))).thenReturn(List.of());

        VendasDTO vendas = service().montarVendas(dia, dia, List.of());

        assertThat(vendas.kpis().vendasNoPeriodo()).isEqualTo(4);
        assertThat(vendas.kpis().precoMedio()).isEqualByComparingTo("25.00");
    }

    @Test
    @DisplayName("com filtro de categorias repassa os ids para resumo e top produtos")
    void comFiltro() {
        ResumoVendasProjection r = resumo(0, "0");
        when(itemVendaRepository.resumo(any(), any(), anyBoolean(), anyList())).thenReturn(r);
        when(itemVendaRepository.categorias(any(), any(), any())).thenReturn(List.of());
        when(itemVendaRepository.topProdutos(any(), any(), anyBoolean(), anyList(), any())).thenReturn(List.of());
        LocalDate d = LocalDate.of(2026, 1, 1);

        service().montarVendas(d, d, List.of(2, 3));

        verify(itemVendaRepository).resumo(d.atStartOfDay(), d.plusDays(1).atStartOfDay(), true, List.of(2, 3));
    }

    @Test
    @DisplayName("montarEstoque soma ruim + crítico em precisam de reposição")
    void montarEstoque() {
        EstoqueResumoProjection e = mock(EstoqueResumoProjection.class);
        when(e.getBom()).thenReturn(5L);
        when(e.getMedio()).thenReturn(4L);
        when(e.getRuim()).thenReturn(3L);
        when(e.getCritico()).thenReturn(2L);
        when(produtoRepository.estoqueResumo()).thenReturn(e);

        var estoque = service().montarEstoque();

        assertThat(estoque.bom()).isEqualTo(5);
        assertThat(estoque.precisamReposicao()).isEqualTo(5);
    }

    @Test
    @DisplayName("montar junta a aba Vendas e a aba Estoque")
    void montar() {
        ResumoVendasProjection r = resumo(1, "50");
        when(itemVendaRepository.resumo(any(), any(), anyBoolean(), anyList())).thenReturn(r);
        when(itemVendaRepository.categorias(any(), any(), any())).thenReturn(List.of());
        when(itemVendaRepository.topProdutos(any(), any(), anyBoolean(), anyList(), any())).thenReturn(List.of());
        when(produtoRepository.estoqueResumo()).thenReturn(mock(EstoqueResumoProjection.class));
        LocalDate d = LocalDate.of(2026, 1, 1);

        DashboardDTO dto = service().montar(d, d, null);

        assertThat(dto.kpis().faturamento()).isEqualByComparingTo("50");
        assertThat(dto.estoque().bom()).isZero();
    }
}
