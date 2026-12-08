package school.sptech.vastiny_projeto.e2e.uat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UAT 4 - Validar inclusão de produtos no carrinho, cálculo e finalização da venda")
class Uat04CarrinhoVendaE2ETest extends UatE2ETestBase {

    private Integer abrirCarrinho() throws Exception {
        return ler(chamar(post("/vendas")).andExpect(status().isCreated()).andReturn(), "$.id");
    }

    /** Carrinho novo (pré-requisito da planilha) já com o BZ-001, quantidade 1. */
    private Integer carrinhoCom(Integer produtoId) throws Exception {
        Integer carrinho = abrirCarrinho();
        chamar(post("/vendas/" + carrinho + "/itens"), "{\"produtoId\":%d}".formatted(produtoId)).andExpect(status().isCreated());
        return carrinho;
    }

    @Test
    @Order(1)
    @DisplayName("ID01 Adicionar produto ao carrinho")
    void id01() throws Exception {
        Integer bz001 = bz001ComSaldo(14);
        Integer carrinho = abrirCarrinho();

        chamar(post("/vendas/" + carrinho + "/itens"), "{\"produtoId\":%d}".formatted(bz001))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itens[0].codigo").value("BZ-001"))
                .andExpect(jsonPath("$.itens[0].nome").value("Buzina Caracol 12V Grave/Aguda (par)"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(1))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(89.9))
                .andExpect(jsonPath("$.valor").value(89.9));
    }

    @Test
    @Order(2)
    @DisplayName("ID02 Alterar quantidade e conferir totais (2 x R$ 89,90 = R$ 179,80)")
    void id02() throws Exception {
        Integer bz001 = bz001ComSaldo(14);
        Integer carrinho = carrinhoCom(bz001);

        chamar(put("/vendas/" + carrinho + "/itens/" + bz001), "{\"quantidade\":2}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].quantidade").value(2))
                .andExpect(jsonPath("$.subtotal").value(179.8))
                .andExpect(jsonPath("$.descontos").value(0.0))
                .andExpect(jsonPath("$.valor").value(179.8));
    }

    @Test
    @Order(3)
    @DisplayName("ID03 Associar cliente e validar regra de preço (empresa R$ 78,74; pessoa física R$ 89,90)")
    void id03() throws Exception {
        Integer bz001 = bz001ComSaldo(14);
        Integer carrinho = carrinhoCom(bz001);
        chamar(put("/vendas/" + carrinho + "/itens/" + bz001), "{\"quantidade\":2}").andExpect(status().isOk());
        Integer eduardo = cliente("Eduardo Ribeiro", "(11) 90000-0001", "EMPRESA");
        Integer nicolas = cliente("Nicolas Mazza", "(11) 90000-0002", "PESSOA_FISICA");

        chamar(put("/vendas/" + carrinho), "{\"clienteId\":%d}".formatted(eduardo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteTipo").value("EMPRESA"))
                .andExpect(jsonPath("$.itens[0].tipoPreco").value("EMPRESA"))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(78.74))
                .andExpect(jsonPath("$.valor").value(157.48));

        chamar(put("/vendas/" + carrinho), "{\"clienteId\":%d}".formatted(nicolas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteTipo").value("PESSOA_FISICA"))
                .andExpect(jsonPath("$.itens[0].tipoPreco").value("PESSOA_FISICA"))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(89.9))
                .andExpect(jsonPath("$.valor").value(179.8));
    }

    @Test
    @Order(4)
    @DisplayName("ID04 Impedir finalização de carrinho vazio")
    void id04() throws Exception {
        Integer vazio = abrirCarrinho();

        chamar(post("/vendas/" + vazio + "/finalizar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.itens").value("Adicione pelo menos um produto ao carrinho."));
        chamar(get("/vendas/" + vazio)).andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    @Order(5)
    @DisplayName("ID05 Revisar e finalizar venda (BZ-001, 1 unidade, Nicolas Mazza)")
    void id05() throws Exception {
        Integer bz001 = bz001ComSaldo(14);
        Integer nicolas = cliente("Nicolas Mazza", "(11) 90000-0002", "PESSOA_FISICA");
        int saldoAntes = quantidade(bz001);
        Integer venda = ler(chamar(post("/vendas"), "{\"clienteId\":%d}".formatted(nicolas))
                .andExpect(status().isCreated()).andReturn(), "$.id");
        chamar(post("/vendas/" + venda + "/itens"), "{\"produtoId\":%d}".formatted(bz001)).andExpect(status().isCreated());

        // revisar o pedido
        chamar(get("/vendas/" + venda))
                .andExpect(jsonPath("$.clienteNome").value("Nicolas Mazza"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(1))
                .andExpect(jsonPath("$.valor").value(89.9));

        chamar(post("/vendas/" + venda + "/finalizar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZADA"))
                .andExpect(jsonPath("$.numero").value(notNullValue()))
                .andExpect(jsonPath("$.clienteNome").value("Nicolas Mazza"))
                .andExpect(jsonPath("$.valor").value(89.9));

        chamar(get("/produtos/" + bz001)).andExpect(jsonPath("$.quantidade").value(saldoAntes - 1));
    }
}
