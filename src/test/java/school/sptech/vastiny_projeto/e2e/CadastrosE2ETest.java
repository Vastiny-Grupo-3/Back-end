package school.sptech.vastiny_projeto.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("E2E - Categorias e clientes")
class CadastrosE2ETest extends E2ETestBase {

    @Test
    @DisplayName("categoria: criar, buscar, listar, editar e excluir")
    void crudCategoria() throws Exception {
        String nome = unico("Baterias");
        Integer id = criarCategoria(nome);

        chamar(get("/categorias/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(nome))
                .andExpect(jsonPath("$.criterios.bom").value(20))
                .andExpect(jsonPath("$.criterios.critico").value(2));
        chamar(get("/categorias")).andExpect(status().isOk()).andExpect(jsonPath("$[*].nome", hasItem(nome)));

        String novoNome = unico("Baterias Moto");
        chamar(put("/categorias/" + id), "{\"nome\":\"%s\",\"criterios\":{\"bom\":9,\"medio\":6,\"ruim\":3,\"critico\":1}}".formatted(novoNome))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(novoNome))
                .andExpect(jsonPath("$.criterios.medio").value(6));

        chamar(delete("/categorias/" + id)).andExpect(status().isNoContent());
        chamar(get("/categorias/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Categoria não encontrada."));
    }

    @Test
    @DisplayName("categoria: nome repetido 409, faixas fora de ordem 400, campos faltando 400, com produtos não exclui")
    void regrasCategoria() throws Exception {
        String nome = unico("Filtros");
        Integer id = criarCategoria(nome);

        chamar(post("/categorias"), "{\"nome\":\"%s\",\"criterios\":{\"bom\":5,\"medio\":4,\"ruim\":3,\"critico\":2}}".formatted(nome.toUpperCase()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.nome").value("Categoria com este nome já existe."));
        chamar(post("/categorias"), "{\"nome\":\"%s\",\"criterios\":{\"bom\":1,\"medio\":4,\"ruim\":3,\"critico\":2}}".formatted(unico("X")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['erros']['criterios.bom']").exists());
        chamar(post("/categorias"), "{\"nome\":\"\",\"criterios\":{\"bom\":-1,\"medio\":4,\"ruim\":3}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("Informe um nome da categoria."))
                .andExpect(jsonPath("$['erros']['criterios.critico']").exists());

        criarProduto(id, unico("F"), 1);
        chamar(delete("/categorias/" + id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.categoria").value("Esta categoria possui produtos e não pode ser excluída."));
    }

    @Test
    @DisplayName("id com tipo errado na URL responde 400")
    void idInvalido() throws Exception {
        chamar(get("/categorias/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.id").value("Valor inválido."));
    }

    @Test
    @DisplayName("cliente: criar (PF por padrão), buscar, listar, editar com histórico de versões e excluir")
    void crudCliente() throws Exception {
        String nome = unico("Eduardo");
        Integer id = ler(chamar(post("/clientes"), "{\"nome\":\"%s\",\"telefone\":\"(11) 98765-4321\"}".formatted(nome))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("PESSOA_FISICA"))
                .andExpect(jsonPath("$.descricao").value(""))
                .andExpect(jsonPath("$.dataCadastro").exists())
                .andReturn(), "$.id");

        chamar(get("/clientes/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value(nome));
        chamar(get("/clientes")).andExpect(status().isOk()).andExpect(jsonPath("$[*].id", hasItem(id)));

        chamar(put("/clientes/" + id), "{\"nome\":\"  %s Jr  \",\"telefone\":\"(11) 1111-2222\",\"descricao\":\"VIP\",\"tipo\":\"PESSOA_FISICA\"}".formatted(nome))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value(nome + " Jr"))
                .andExpect(jsonPath("$.descricao").value("VIP"));

        chamar(get("/clientes/versoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.clienteId == %d)].nome".formatted(id), hasItem(nome)))
                .andExpect(jsonPath("$[?(@.clienteId == %d)].nome".formatted(id), hasItem(nome + " Jr")));

        chamar(delete("/clientes/" + id)).andExpect(status().isNoContent());
        chamar(get("/clientes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("cliente: sem nome/telefone responde 400; inexistente responde 404")
    void validacoesCliente() throws Exception {
        chamar(post("/clientes"), "{\"nome\":\" \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("Insira um nome"))
                .andExpect(jsonPath("$.erros.telefone").value("Insira um telefone"));
        chamar(put("/clientes/999999"), "{\"nome\":\"A\",\"telefone\":\"1\"}").andExpect(status().isNotFound());
        chamar(delete("/clientes/999999")).andExpect(status().isNotFound());
    }
}
