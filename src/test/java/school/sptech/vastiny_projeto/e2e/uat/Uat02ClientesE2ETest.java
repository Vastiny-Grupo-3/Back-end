package school.sptech.vastiny_projeto.e2e.uat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UAT 2 - Validar cadastro, pesquisa, edição e exclusão de clientes")
class Uat02ClientesE2ETest extends UatE2ETestBase {

    /** Marina Costa, da massa de teste da planilha; cadastra se ainda não existir. */
    private Integer marinaCosta() throws Exception {
        return cliente("Marina Costa", "(11) 91234-5678", "PESSOA_FISICA");
    }

    @Test
    @Order(1)
    @DisplayName("ID01 Cadastrar cliente válido")
    void id01() throws Exception {
        Integer marina = ler(chamar(post("/clientes"),
                        "{\"nome\":\"Marina Costa\",\"telefone\":\"(11) 91234-5678\",\"tipo\":\"PESSOA_FISICA\",\"descricao\":\"Cliente\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Marina Costa"))
                .andExpect(jsonPath("$.telefone").value("(11) 91234-5678"))
                .andExpect(jsonPath("$.tipo").value("PESSOA_FISICA"))
                .andExpect(jsonPath("$.descricao").value("Cliente"))
                .andReturn(), "$.id");

        chamar(get("/clientes")).andExpect(jsonPath("$[?(@.id == %d)].nome".formatted(marina), hasItem("Marina Costa")));
    }

    @Test
    @Order(2)
    @DisplayName("ID02 Validar nome inválido/vazio")
    void id02() throws Exception {
        chamar(post("/clientes"), "{\"nome\":\"\",\"telefone\":\"(11) 91234-5678\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("Insira um nome"));
    }

    @Test
    @Order(3)
    @DisplayName("ID03 Pesquisar cliente existente (a lista traz o cliente pelo nome e pelo telefone; o filtro é feito na tela)")
    void id03() throws Exception {
        cliente("Eduardo Ribeiro", "(11) 90000-0001", "EMPRESA");

        chamar(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome =~ /.*Eduardo Ribeiro.*/)].telefone", hasItem("(11) 90000-0001")))
                .andExpect(jsonPath("$[?(@.telefone =~ /.*90000-0001.*/)].nome", hasItem("Eduardo Ribeiro")));
    }

    @Test
    @Order(4)
    @DisplayName("ID04 Editar cliente")
    void id04() throws Exception {
        Integer marina = marinaCosta();

        chamar(put("/clientes/" + marina),
                        "{\"nome\":\"Marina Costa\",\"telefone\":\"(11) 99888-7766\",\"tipo\":\"PESSOA_FISICA\",\"descricao\":\"Cliente\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefone").value("(11) 99888-7766"));

        chamar(get("/clientes/" + marina)).andExpect(jsonPath("$.telefone").value("(11) 99888-7766"));
    }

    @Test
    @Order(5)
    @DisplayName("ID05 Consultar detalhes e excluir")
    void id05() throws Exception {
        Integer marina = marinaCosta();

        chamar(get("/clientes/" + marina))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Marina Costa"))
                .andExpect(jsonPath("$.tipo").value("PESSOA_FISICA"));

        chamar(delete("/clientes/" + marina)).andExpect(status().isNoContent());

        chamar(get("/clientes/" + marina)).andExpect(status().isNotFound());
        chamar(get("/clientes")).andExpect(jsonPath("$[*].id", not(hasItem(marina))));
    }
}
