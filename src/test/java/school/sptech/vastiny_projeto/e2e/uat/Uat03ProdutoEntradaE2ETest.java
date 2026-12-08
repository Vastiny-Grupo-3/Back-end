package school.sptech.vastiny_projeto.e2e.uat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UAT 3 - Validar cadastro de produto e entrada de quantidade no estoque")
class Uat03ProdutoEntradaE2ETest extends UatE2ETestBase {

    private String corpo(String nome, int categoria, int quantidade) {
        return """
                {"descricao":"%s","codigos":["UAT-BZ-001"],"categoriaId":%d,
                 "valorCompra":50.00,"precoEmpresa":65.00,"precoConsumidor":75.00,"quantidade":%d}
                """.formatted(nome, categoria, quantidade);
    }

    /** Produto UAT-BZ-001 da planilha com o saldo pedido. */
    private Integer produtoUatComSaldo(int saldo) throws Exception {
        return produtoComSaldo("UAT-BZ-001", corpo("Produto UAT - Buzina", categoria("Buzinas"), saldo), saldo);
    }

    @Test
    @Order(1)
    @DisplayName("ID01 Cadastrar produto válido")
    void id01() throws Exception {
        int buzinas = categoria("Buzinas");
        removerProduto("UAT-BZ-001");

        Integer produto = ler(chamar(post("/produtos"), corpo("Produto UAT - Buzina", buzinas, 5))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value("Produto UAT - Buzina"))
                .andExpect(jsonPath("$.codigos[0]").value("UAT-BZ-001"))
                .andExpect(jsonPath("$.categoriaId").value(buzinas))
                .andExpect(jsonPath("$.valorCompra").value(50.0))
                .andExpect(jsonPath("$.precoEmpresa").value(65.0))
                .andExpect(jsonPath("$.precoConsumidor").value(75.0))
                .andExpect(jsonPath("$.quantidade").value(5))
                .andReturn(), "$.id");

        chamar(get("/produtos")).andExpect(jsonPath("$[?(@.id == %d)].quantidade".formatted(produto), hasItem(5)));
    }

    @Test
    @Order(2)
    @DisplayName("ID02 Validar campos obrigatórios")
    void id02() throws Exception {
        chamar(post("/produtos"), corpo("", categoria("Buzinas"), 5))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.descricao").value("Informe o nome do produto."));
    }

    @Test
    @Order(3)
    @DisplayName("ID03 Pesquisar produto cadastrado (a lista traz o produto pelo nome e pelo código; o filtro é feito na tela)")
    void id03() throws Exception {
        Integer produto = produtoUatComSaldo(5);
        bz001ComSaldo(14); // outra buzina no catálogo, que não pode aparecer na pesquisa

        chamar(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.descricao == 'Produto UAT - Buzina')].id", contains(produto)))
                .andExpect(jsonPath("$[?('UAT-BZ-001' in @.codigos)].id", contains(produto)));
        chamar(get("/produtos/" + produto)).andExpect(status().isOk()).andExpect(jsonPath("$.descricao").value("Produto UAT - Buzina"));
    }

    @Test
    @Order(4)
    @DisplayName("ID04 Registrar entrada de estoque")
    void id04() throws Exception {
        Integer produto = produtoUatComSaldo(5);

        chamar(post("/produtos/" + produto + "/entradas"), "{\"quantidade\":10}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(15));

        chamar(get("/movimentacoes").param("tipo", "ENTRADA"))
                .andExpect(jsonPath("$[?(@.produtoId == %d)].quantidadeAntes".formatted(produto), hasItem(5)))
                .andExpect(jsonPath("$[?(@.produtoId == %d)].quantidadeDepois".formatted(produto), hasItem(15)));
    }

    @Test
    @Order(5)
    @DisplayName("ID05 Validar quantidade de entrada (0 e -2)")
    void id05() throws Exception {
        Integer produto = produtoUatComSaldo(15);

        for (int quantidade : new int[]{0, -2}) {
            chamar(post("/produtos/" + produto + "/entradas"), "{\"quantidade\":%d}".formatted(quantidade))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erros.quantidade").value("Informe uma quantidade maior que zero."));
        }
        chamar(get("/produtos/" + produto)).andExpect(jsonPath("$.quantidade").value(15));
    }
}
