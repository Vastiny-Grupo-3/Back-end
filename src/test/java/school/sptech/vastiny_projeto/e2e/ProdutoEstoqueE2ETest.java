package school.sptech.vastiny_projeto.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("E2E - Produtos, imagens e estoque")
class ProdutoEstoqueE2ETest extends E2ETestBase {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @Test
    @DisplayName("produto: cadastrar com imagem enviada e faixa própria, buscar, listar, editar e ver o histórico de cadastro")
    void crudProduto() throws Exception {
        Integer categoria = criarCategoria(unico("Iluminação"));
        MvcResult upload = mockMvc.perform(multipart("/imagens")
                        .file(new MockMultipartFile("arquivo", "lampada.png", "image/png", PNG))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url", startsWith("/uploads/produtos/")))
                .andReturn();
        String url = ler(upload, "$.url");

        // a foto é pública (a tag <img> não manda token)
        mockMvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().bytes(PNG));

        String codigo = unico("H4");
        String json = """
                {"descricao":"  Lâmpada H4  ","codigos":["%s","%s-B"],"categoriaId":%d,"imagem":"%s",
                 "valorCompra":10,"precoEmpresa":15.5,"precoConsumidor":22.9,"quantidade":12,
                 "faixaPropria":{"bom":10,"medio":6,"ruim":3,"critico":1}}
                """.formatted(codigo, codigo, categoria, url);
        Integer id = ler(chamar(post("/produtos"), json)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value("Lâmpada H4"))
                .andExpect(jsonPath("$.codigos[1]").value(codigo + "-B"))
                .andExpect(jsonPath("$.imagem").value(url))
                .andExpect(jsonPath("$.quantidade").value(12))
                .andExpect(jsonPath("$.faixaPropria.bom").value(10))
                .andReturn(), "$.id");

        chamar(get("/produtos/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.precoEmpresa").value(15.5));
        chamar(get("/produtos")).andExpect(status().isOk()).andExpect(jsonPath("$[*].id", hasItem(id)));
        chamar(get("/produtos/cadastros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.produtoId == %d)].lucro".formatted(id), hasItem(12.9)))
                .andExpect(jsonPath("$[?(@.produtoId == %d)].lucroEmpresa".formatted(id), hasItem(5.5)));

        // editar não muda a quantidade
        String edicao = """
                {"descricao":"Lâmpada H4 Super","codigos":["%s"],"categoriaId":%d,
                 "valorCompra":11,"precoEmpresa":16,"precoConsumidor":23,"quantidade":999}
                """.formatted(codigo, categoria);
        chamar(put("/produtos/" + id), edicao)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Lâmpada H4 Super"))
                .andExpect(jsonPath("$.quantidade").value(12))
                .andExpect(jsonPath("$.faixaPropria").doesNotExist());
    }

    @Test
    @DisplayName("produto: validações 400, código repetido 409, categoria e imagem inválidas")
    void regrasProduto() throws Exception {
        Integer categoria = criarCategoria(unico("Velas"));
        String codigo = unico("NGK");
        criarProduto(categoria, codigo, 1);

        chamar(post("/produtos"), "{\"codigos\":[],\"valorCompra\":-1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.descricao").value("Informe o nome do produto."))
                .andExpect(jsonPath("$.erros.codigos").value("Informe de 1 a 4 códigos."))
                .andExpect(jsonPath("$.erros.categoriaId").value("Escolha uma categoria."))
                .andExpect(jsonPath("$.erros.valorCompra").value("Informe um valor válido."));

        String repetido = """
                {"descricao":"Outro","codigos":["%s"],"categoriaId":%d,
                 "valorCompra":1,"precoEmpresa":1,"precoConsumidor":1,"quantidade":1}
                """.formatted(codigo.toLowerCase(), categoria);
        chamar(post("/produtos"), repetido)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.codigos").value("Este código já está em uso."));

        String semCategoria = """
                {"descricao":"Outro","codigos":["%s"],"categoriaId":999999,
                 "valorCompra":1,"precoEmpresa":1,"precoConsumidor":1,"quantidade":1}
                """.formatted(unico("Z"));
        chamar(post("/produtos"), semCategoria)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.categoriaId").value("Categoria não encontrada."));

        String imagemDeFora = """
                {"descricao":"Outro","codigos":["%s"],"categoriaId":%d,"imagem":"http://x.com/a.png",
                 "valorCompra":1,"precoEmpresa":1,"precoConsumidor":1,"quantidade":1}
                """.formatted(unico("Z"), categoria);
        chamar(post("/produtos"), imagemDeFora)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.imagem").value("Imagem inválida."));

        chamar(get("/produtos/999999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("imagem: sem arquivo e formato inválido respondem 400")
    void imagemInvalida() throws Exception {
        mockMvc.perform(multipart("/imagens").header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.arquivo").value("Envie uma imagem."));
        mockMvc.perform(multipart("/imagens")
                        .file(new MockMultipartFile("arquivo", "virus.exe", "image/png", PNG))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.arquivo").value("Escolha uma imagem JPG, PNG ou WebP."));
    }

    @Test
    @DisplayName("estoque: entrada soma, saída subtrai com justificativa, nunca fica negativo e tudo vai para o histórico")
    void entradaESaida() throws Exception {
        Integer categoria = criarCategoria(unico("Fusíveis"));
        Integer id = criarProduto(categoria, unico("FUS"), 5);

        chamar(post("/produtos/" + id + "/entradas"), "{\"quantidade\":10}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(15));
        chamar(post("/produtos/" + id + "/saidas"), "{\"quantidade\":4,\"justificativa\":\"  Avaria  \"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(11));

        chamar(post("/produtos/" + id + "/saidas"), "{\"quantidade\":12,\"justificativa\":\"Perda\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.quantidade").value("A quantidade não pode ser maior que o estoque disponível."));
        chamar(post("/produtos/" + id + "/saidas"), "{\"quantidade\":0}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.quantidade").exists())
                .andExpect(jsonPath("$.erros.justificativa").value("Informe uma justificativa."));
        chamar(post("/produtos/999999/entradas"), "{\"quantidade\":1}").andExpect(status().isNotFound());

        chamar(get("/movimentacoes").param("tipo", "SAIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.produtoId == %d)].justificativa".formatted(id), hasItem("Avaria")))
                .andExpect(jsonPath("$[*].tipo", not(hasItem("ENTRADA"))));
        chamar(get("/movimentacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.produtoId == %d)].quantidadeDepois".formatted(id), hasItem(15)));
        chamar(get("/movimentacoes").param("tipo", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.tipo").value("Valor inválido."));
    }

    @Test
    @DisplayName("excluir: produto sem histórico é apagado; com movimentação é desativado e some da lista")
    void excluirProduto() throws Exception {
        Integer categoria = criarCategoria(unico("Relés"));
        String codigo = unico("RELE");
        Integer semHistorico = criarProduto(categoria, unico("R"), 1);
        Integer comHistorico = criarProduto(categoria, codigo, 1);
        chamar(post("/produtos/" + comHistorico + "/entradas"), "{\"quantidade\":1}").andExpect(status().isOk());

        chamar(delete("/produtos/" + semHistorico)).andExpect(status().isNoContent());
        chamar(delete("/produtos/" + comHistorico)).andExpect(status().isNoContent());

        chamar(get("/produtos/" + semHistorico)).andExpect(status().isNotFound());
        chamar(get("/produtos/" + comHistorico)).andExpect(status().isNotFound());
        chamar(get("/produtos")).andExpect(jsonPath("$[*].id", not(hasItem(comHistorico))));
        // o código do produto desativado fica livre
        criarProduto(categoria, codigo, 1);
    }
}
