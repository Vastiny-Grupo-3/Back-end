package school.sptech.vastiny_projeto.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("E2E - Carrinho, venda, histórico e dashboard")
class VendaFluxoE2ETest extends E2ETestBase {

    private Integer abrirCarrinho(Integer clienteId) throws Exception {
        String corpo = clienteId == null ? null : "{\"clienteId\":%d}".formatted(clienteId);
        MvcResult r = chamar(post("/vendas"), corpo)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.numero").value(nullValue()))
                .andReturn();
        return ler(r, "$.id");
    }

    @Test
    @DisplayName("fluxo completo: cliente EMPRESA → itens → desconto → troca de cliente → finalizar → estoque baixa → histórico e dashboard")
    void fluxoCompleto() throws Exception {
        Integer categoria = criarCategoria(unico("Baterias"));
        Integer bateria = criarProduto(categoria, unico("BAT"), 5);   // compra 10, empresa 15, consumidor 20
        Integer lampada = criarProduto(categoria, unico("LAM"), 3);
        String nomeEmpresa = unico("Oficina do Zé");
        Integer empresa = criarCliente(nomeEmpresa, "EMPRESA");
        LocalDate hoje = LocalDate.now();

        Integer venda = abrirCarrinho(empresa);
        chamar(get("/vendas").param("status", "ABERTA")).andExpect(jsonPath("$[*].id", hasItem(venda)));

        // item entra com quantidade 1 e preço de empresa
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(bateria))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteTipo").value("EMPRESA"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(1))
                .andExpect(jsonPath("$.itens[0].tipoPreco").value("EMPRESA"))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(15.0));
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(lampada)).andExpect(status().isCreated());

        // regras do carrinho
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(bateria))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.produtoId").value("Este produto já está no carrinho."));
        chamar(post("/vendas/" + venda + "/itens"), "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.produtoId").value("Escolha um produto."));
        chamar(put("/vendas/" + venda + "/itens/" + bateria), "{\"quantidade\":6}")
                .andExpect(status().isConflict());
        chamar(put("/vendas/" + venda + "/itens/" + bateria), "{\"desconto\":999}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.desconto").value("O desconto não pode ser maior que o valor do item."));

        // 3 baterias com R$ 5 de desconto: linha 45, total 40
        chamar(put("/vendas/" + venda + "/itens/" + bateria), "{\"quantidade\":3,\"desconto\":5}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].valorLinha").value(45.0))
                .andExpect(jsonPath("$.itens[0].total").value(40.0));

        // remover a lâmpada
        chamar(delete("/vendas/" + venda + "/itens/" + lampada))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(1));
        chamar(delete("/vendas/" + venda + "/itens/" + lampada)).andExpect(status().isNotFound());

        // tirar o cliente: o item passa para o preço do consumidor (3 x 20 = 60 - 5 = 55)
        chamar(put("/vendas/" + venda), "{\"clienteId\":null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(nullValue()))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(20.0))
                .andExpect(jsonPath("$.valor").value(55.0));
        // voltar para a empresa: 3 x 15 = 45 - 5 = 40; lucro = 3 x (15 - 10) - 5 = 10
        chamar(put("/vendas/" + venda), "{\"clienteId\":%d}".formatted(empresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(45.0))
                .andExpect(jsonPath("$.descontos").value(5.0))
                .andExpect(jsonPath("$.valor").value(40.0))
                .andExpect(jsonPath("$.lucro").value(10.0))
                .andExpect(jsonPath("$.quantidadeProdutos").value(3));

        // finalizar
        MvcResult finalizada = chamar(post("/vendas/" + venda + "/finalizar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZADA"))
                .andExpect(jsonPath("$.numero").value(notNullValue()))
                .andExpect(jsonPath("$.data").value(notNullValue()))
                .andExpect(jsonPath("$.clienteNome").value(nomeEmpresa))
                .andReturn();
        Integer numero = ler(finalizada, "$.numero");

        chamar(get("/produtos/" + bateria)).andExpect(jsonPath("$.quantidade").value(2));
        chamar(get("/vendas/" + venda)).andExpect(status().isOk()).andExpect(jsonPath("$.numero").value(numero));
        chamar(get("/vendas").param("status", "FINALIZADA")).andExpect(jsonPath("$[*].id", hasItem(venda)));

        // venda finalizada não muda mais
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(lampada))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.status").value("Esta venda já foi finalizada e não pode ser alterada."));
        chamar(delete("/vendas/" + venda)).andExpect(status().isConflict());
        chamar(post("/vendas/" + venda + "/finalizar")).andExpect(status().isConflict());

        // a próxima venda recebe o número seguinte
        Integer outra = abrirCarrinho(null);
        chamar(post("/vendas/" + outra + "/itens"), "{\"produtoId\":%d}".formatted(lampada))
                .andExpect(jsonPath("$.itens[0].tipoPreco").value("PESSOA_FISICA"));
        Integer proximo = ler(chamar(post("/vendas/" + outra + "/finalizar")).andExpect(status().isOk()).andReturn(), "$.numero");
        assertThat(proximo).isGreaterThan(numero);

        // histórico por cliente
        chamar(get("/historico/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.clienteId == %d)].quantidadeVendas".formatted(empresa), hasItem(1)))
                .andExpect(jsonPath("$[?(@.clienteId == %d)].valorTotal".formatted(empresa), hasItem(40.0)))
                .andExpect(jsonPath("$[?(@.clienteId == %d)].lucroTotal".formatted(empresa), hasItem(10.0)));

        // dashboard filtrado pela categoria deste teste: 2 vendas, 40 + 20 = 60 faturados
        chamar(get("/dashboard/vendas").param("inicio", hoje.toString()).param("fim", hoje.toString())
                        .param("categorias", categoria.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.vendasNoPeriodo").value(2))
                .andExpect(jsonPath("$.kpis.faturamento").value(60.0))
                .andExpect(jsonPath("$.kpis.precoMedio").value(30.0))
                .andExpect(jsonPath("$.topProdutos[0].qtdVendida").value(3));
        chamar(get("/dashboard").param("inicio", hoje.toString()).param("fim", hoje.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis").exists())
                .andExpect(jsonPath("$.categorias").isArray())
                .andExpect(jsonPath("$.estoque.precisamReposicao").exists());
        chamar(get("/dashboard/estoque")).andExpect(status().isOk()).andExpect(jsonPath("$.bom").exists());
    }

    @Test
    @DisplayName("finalizar com estoque insuficiente responde 409 e não baixa nada")
    void finalizarSemEstoque() throws Exception {
        Integer categoria = criarCategoria(unico("Cabos"));
        Integer cabo = criarProduto(categoria, unico("CABO"), 2);
        Integer venda = abrirCarrinho(null);
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(cabo)).andExpect(status().isCreated());
        chamar(put("/vendas/" + venda + "/itens/" + cabo), "{\"quantidade\":2}").andExpect(status().isOk());

        // outra pessoa dá baixa no estoque antes da finalização
        chamar(post("/produtos/" + cabo + "/saidas"), "{\"quantidade\":1,\"justificativa\":\"Uso interno\"}").andExpect(status().isOk());

        chamar(post("/vendas/" + venda + "/finalizar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.itens").value(org.hamcrest.Matchers.containsString("(disponível: 1)")));
        chamar(get("/produtos/" + cabo)).andExpect(jsonPath("$.quantidade").value(1));
        chamar(get("/vendas/" + venda)).andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    @DisplayName("carrinho vazio não finaliza, produto sem estoque não entra, cliente inexistente 400 e descarte 204")
    void regrasDoCarrinho() throws Exception {
        Integer categoria = criarCategoria(unico("Sensores"));
        Integer zerado = criarProduto(categoria, unico("SEN"), 0);
        Integer venda = abrirCarrinho(null);

        chamar(post("/vendas/" + venda + "/finalizar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.itens").value("Adicione pelo menos um produto ao carrinho."));
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(zerado))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.produtoId").value("Produto sem estoque."));
        chamar(put("/vendas/" + venda), "{\"clienteId\":999999}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.clienteId").value("Cliente não encontrado."));

        chamar(delete("/vendas/" + venda)).andExpect(status().isNoContent());
        chamar(get("/vendas/" + venda)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("excluir cliente com venda mantém a venda com o nome do cliente gravado")
    void excluirClienteComVenda() throws Exception {
        Integer categoria = criarCategoria(unico("Alarmes"));
        Integer alarme = criarProduto(categoria, unico("ALA"), 3);
        String nome = unico("Juliana");
        Integer cliente = criarCliente(nome, "PESSOA_FISICA");
        Integer venda = abrirCarrinho(cliente);
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(alarme)).andExpect(status().isCreated());
        chamar(post("/vendas/" + venda + "/finalizar")).andExpect(status().isOk());

        chamar(delete("/clientes/" + cliente)).andExpect(status().isNoContent());

        chamar(get("/vendas/" + venda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(nullValue()))
                .andExpect(jsonPath("$.clienteNome").value(nome));
    }

    @Test
    @DisplayName("dashboard: período invertido, parâmetro ausente e data mal formatada respondem 400")
    void dashboardInvalido() throws Exception {
        chamar(get("/dashboard").param("inicio", "2026-05-02").param("fim", "2026-05-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.inicio").value("A data inicial não pode ser maior que a data final."));
        chamar(get("/dashboard/vendas").param("inicio", "2026-05-02"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.fim").value("Informe este parâmetro."));
        chamar(get("/dashboard/vendas").param("inicio", "02/05/2026").param("fim", "2026-05-03"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.inicio").value("Valor inválido."));
    }
}
