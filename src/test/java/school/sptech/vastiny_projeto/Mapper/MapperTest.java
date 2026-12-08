package school.sptech.vastiny_projeto.Mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.vastiny_projeto.DTO.Auth.AuthRequestDto;
import school.sptech.vastiny_projeto.DTO.Categoria.CategoriaRequestDto;
import school.sptech.vastiny_projeto.DTO.Categoria.CategoriaResponseDto;
import school.sptech.vastiny_projeto.DTO.Categoria.CriteriosDto;
import school.sptech.vastiny_projeto.DTO.ClienteVersao.ClienteVersaoResponseDto;
import school.sptech.vastiny_projeto.DTO.Clientes.ClienteRequestDto;
import school.sptech.vastiny_projeto.DTO.Clientes.ClienteResponseDto;
import school.sptech.vastiny_projeto.DTO.Dashboard.EstoqueDTO;
import school.sptech.vastiny_projeto.DTO.Dashboard.KpiVendasDTO;
import school.sptech.vastiny_projeto.DTO.Movimentacao.MovimentacaoResponseDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoCadastroResponseDto;
import school.sptech.vastiny_projeto.DTO.Produto.ProdutoResponseDto;
import school.sptech.vastiny_projeto.DTO.Usuario.UsuarioRequestDto;
import school.sptech.vastiny_projeto.DTO.Venda.ItemVendaResponseDto;
import school.sptech.vastiny_projeto.DTO.Venda.VendaResponseDto;
import school.sptech.vastiny_projeto.DTO.projection.CategoriaVendidaProjection;
import school.sptech.vastiny_projeto.DTO.projection.EstoqueResumoProjection;
import school.sptech.vastiny_projeto.DTO.projection.ResumoVendasProjection;
import school.sptech.vastiny_projeto.DTO.projection.TopProdutoProjection;
import school.sptech.vastiny_projeto.Enums.TipoCliente;
import school.sptech.vastiny_projeto.Enums.TipoMovimentacao;
import school.sptech.vastiny_projeto.entity.Categoria;
import school.sptech.vastiny_projeto.entity.Cliente;
import school.sptech.vastiny_projeto.entity.ClienteVersao;
import school.sptech.vastiny_projeto.entity.MovimentacaoEstoque;
import school.sptech.vastiny_projeto.entity.Produto;
import school.sptech.vastiny_projeto.entity.ProdutoCadastro;
import school.sptech.vastiny_projeto.entity.Usuario;
import school.sptech.vastiny_projeto.entity.Venda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static school.sptech.vastiny_projeto.Fixtures.cliente;
import static school.sptech.vastiny_projeto.Fixtures.item;
import static school.sptech.vastiny_projeto.Fixtures.produto;
import static school.sptech.vastiny_projeto.Fixtures.vendaAberta;

class MapperTest {

    @Test
    @DisplayName("VendaMapper calcula valor da linha, total, lucro e totais da venda")
    void vendaTotais() {
        Venda venda = vendaAberta(1);
        venda.setCliente(cliente(4, TipoCliente.EMPRESA));
        venda.setClienteNome("Cliente 4");
        item(venda, produto(1, 9), 2, "20.00", "5.00");   // linha 40, total 35, lucro 2*(10) - 5 = 15
        item(venda, produto(2, 9), 1, "15.00", "0");      // linha 15, total 15, lucro 5

        VendaResponseDto dto = VendaMapper.toResponse(venda);

        assertThat(dto.subtotal()).isEqualTo(new BigDecimal("55.00"));
        assertThat(dto.descontos()).isEqualTo(new BigDecimal("5.00"));
        assertThat(dto.valor()).isEqualTo(new BigDecimal("50.00"));
        assertThat(dto.lucro()).isEqualTo(new BigDecimal("20.00"));
        assertThat(dto.quantidadeProdutos()).isEqualTo(3);
        assertThat(dto.clienteId()).isEqualTo(4);
        assertThat(dto.clienteTipo()).isEqualTo(TipoCliente.EMPRESA);
        ItemVendaResponseDto primeiro = dto.itens().get(0);
        assertThat(primeiro.valorLinha()).isEqualTo(new BigDecimal("40.00"));
        assertThat(primeiro.total()).isEqualTo(new BigDecimal("35.00"));
        assertThat(primeiro.lucroUnitario()).isEqualTo(new BigDecimal("10.00"));
        assertThat(primeiro.estoqueDisponivel()).isEqualTo(9);
    }

    @Test
    @DisplayName("VendaMapper limita o desconto ao valor da linha e trata desconto nulo como zero")
    void vendaDescontoLimitado() {
        Venda venda = vendaAberta(1);
        item(venda, produto(1, 9), 1, "15.00", "20.00");
        item(venda, produto(2, 9), 1, "10.00", "0").setDesconto(null);

        VendaResponseDto dto = VendaMapper.toResponse(venda);

        assertThat(dto.itens().get(0).desconto()).isEqualTo(new BigDecimal("20.00"));
        assertThat(dto.itens().get(0).total()).isEqualTo(new BigDecimal("0.00"));
        assertThat(dto.itens().get(1).desconto()).isEqualTo(new BigDecimal("0.00"));
        assertThat(dto.descontos()).isEqualTo(new BigDecimal("15.00"));
        assertThat(dto.clienteId()).isNull();
        assertThat(dto.clienteTipo()).isNull();
        assertThat(VendaMapper.toResponseList(List.of(venda))).hasSize(1);
    }

    @Test
    @DisplayName("DashboardMapper trata nulos como zero e calcula o preço médio")
    void dashboard() {
        ResumoVendasProjection vazio = mock(ResumoVendasProjection.class);
        KpiVendasDTO zerado = DashboardMapper.toKpi(vazio);
        assertThat(zerado.vendasNoPeriodo()).isZero();
        assertThat(zerado.precoMedio()).isEqualByComparingTo("0");

        ResumoVendasProjection cheio = mock(ResumoVendasProjection.class);
        when(cheio.getTotalVendas()).thenReturn(3L);
        when(cheio.getFaturamento()).thenReturn(new BigDecimal("100"));
        when(cheio.getLucro()).thenReturn(new BigDecimal("40"));
        assertThat(DashboardMapper.toKpi(cheio).precoMedio()).isEqualTo(new BigDecimal("33.33"));

        CategoriaVendidaProjection cat = mock(CategoriaVendidaProjection.class);
        when(cat.getCategoria()).thenReturn("Baterias");
        when(cat.getFaturado()).thenReturn(BigDecimal.TEN);
        assertThat(DashboardMapper.toCategorias(List.of(cat)).get(0).categoria()).isEqualTo("Baterias");

        TopProdutoProjection top = mock(TopProdutoProjection.class);
        when(top.getCodigo()).thenReturn("A1");
        when(top.getQtdVendida()).thenReturn(7L);
        assertThat(DashboardMapper.toTopProdutos(List.of(top)).get(0).qtdVendida()).isEqualTo(7);

        EstoqueDTO estoque = DashboardMapper.toEstoque(mock(EstoqueResumoProjection.class));
        assertThat(estoque.precisamReposicao()).isZero();
    }

    @Test
    @DisplayName("ProdutoMapper lista só os códigos preenchidos e a faixa própria quando existe")
    void produtoMapper() {
        Produto p = produto(1, 5);
        p.setCodigo2("  ");
        p.setCodigo3(" X3 ");
        ProdutoResponseDto semFaixa = ProdutoMapper.toResponse(p);
        assertThat(semFaixa.getCodigos()).containsExactly("COD-1", "X3");
        assertThat(semFaixa.getFaixaPropria()).isNull();
        assertThat(semFaixa.getCategoriaId()).isEqualTo(1);

        p.setFaixaBom(10);
        p.setFaixaMedio(5);
        p.setFaixaRuim(2);
        p.setFaixaCritico(1);
        p.setQtdEstoque(null);
        ProdutoResponseDto comFaixa = ProdutoMapper.toResponseList(List.of(p)).get(0);
        assertThat(comFaixa.getFaixaPropria().getBom()).isEqualTo(10);
        assertThat(comFaixa.getQuantidade()).isZero();

        ProdutoCadastro cadastro = new ProdutoCadastro(1, 2, "Lâmpada", "Iluminação", 5,
                BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, LocalDate.of(2026, 1, 1));
        ProdutoCadastroResponseDto c = ProdutoMapper.toCadastroResponseList(List.of(cadastro)).get(0);
        assertThat(c.produtoId()).isEqualTo(2);
        assertThat(c.lucro()).isEqualTo(BigDecimal.ONE);
    }

    @Test
    @DisplayName("CategoriaMapper converte critérios nos dois sentidos e tira espaços do nome")
    void categoriaMapper() {
        Categoria entidade = CategoriaMapper.toEntity(new CategoriaRequestDto("  Baterias ", new CriteriosDto(20, 10, 5, 2)));
        assertThat(entidade.getNome()).isEqualTo("Baterias");
        assertThat(entidade.getNivelBom()).isEqualTo(20);
        assertThat(entidade.getNivelCritico()).isEqualTo(2);

        CategoriaResponseDto dto = CategoriaMapper.toResponseList(List.of(entidade)).get(0);
        assertThat(dto.getCriterios().getMedio()).isEqualTo(10);
        assertThat(dto.getCriterios().getRuim()).isEqualTo(5);
    }

    @Test
    @DisplayName("ClienteMapper usa PF quando o tipo não vem e converte as versões")
    void clienteMapper() {
        Cliente semTipo = ClienteMapper.toEntity(new ClienteRequestDto("Ana", "123", null, null));
        assertThat(semTipo.getTipo()).isEqualTo(TipoCliente.PESSOA_FISICA);
        Cliente empresa = ClienteMapper.toEntity(new ClienteRequestDto("Oficina", "123", "x", TipoCliente.EMPRESA));
        assertThat(empresa.getTipo()).isEqualTo(TipoCliente.EMPRESA);

        Cliente c = new Cliente(3, "Ana", "123", "", TipoCliente.EMPRESA, LocalDateTime.of(2026, 1, 1, 9, 0));
        ClienteResponseDto r = ClienteMapper.toResponse(List.of(c)).get(0);
        assertThat(r.getId()).isEqualTo(3);
        assertThat(r.getDataCadastro()).isEqualTo(c.getDataCadastro());

        ClienteVersao v = new ClienteVersao(9, c, "Ana", "123", "", TipoCliente.EMPRESA, LocalDate.of(2026, 2, 1));
        ClienteVersaoResponseDto vr = ClienteMapper.toVersoes(List.of(v)).get(0);
        assertThat(vr.getClienteId()).isEqualTo(3);
        assertThat(vr.getData()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(vr.getDataCadastro()).isEqualTo(c.getDataCadastro());
    }

    @Test
    @DisplayName("UsuarioMapper e AuthMapper copiam os campos e a resposta não expõe a senha")
    void usuarioEAuth() {
        Usuario u = UsuarioMapper.toEntity(new UsuarioRequestDto("Ana", "a@a.com", "Senha123"));
        assertThat(u.getSenha()).isEqualTo("Senha123");
        u.setId(1);
        assertThat(UsuarioMapper.toResponse(List.of(u)).get(0).getEmail()).isEqualTo("a@a.com");

        Usuario login = AuthMapper.toEntity(new AuthRequestDto("a@a.com", "x"));
        assertThat(login.getEmail()).isEqualTo("a@a.com");
        assertThat(login.getSenha()).isEqualTo("x");
    }

    @Test
    @DisplayName("MovimentacaoMapper separa a data do horário e aceita data nula")
    void movimentacao() {
        MovimentacaoEstoque m = new MovimentacaoEstoque();
        m.setTipo(TipoMovimentacao.ENTRADA);
        m.setProduto(produto(4, 1));
        m.setDataHora(LocalDateTime.of(2026, 3, 4, 10, 30));
        MovimentacaoResponseDto dto = MovimentacaoMapper.toResponseList(List.of(m)).get(0);
        assertThat(dto.produtoId()).isEqualTo(4);
        assertThat(dto.data()).isEqualTo(LocalDate.of(2026, 3, 4));

        m.setDataHora(null);
        assertThat(MovimentacaoMapper.toResponse(m).data()).isNull();
    }
}
