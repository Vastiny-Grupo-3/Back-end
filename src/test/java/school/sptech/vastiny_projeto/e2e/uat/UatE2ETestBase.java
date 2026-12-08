package school.sptech.vastiny_projeto.e2e.uat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.e2e.E2ETestBase;
import school.sptech.vastiny_projeto.entity.Usuario;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes que reproduzem a Planilha de Teste UAT da Sprint 3 (um teste por linha, com o mesmo ID,
 * a mesma massa de teste e a mesma ordem). Entra com a conta de teste da planilha e garante os dados
 * que ela usa como pré-requisito (categoria Buzinas, BZ-001, Eduardo Ribeiro e Nicolas Mazza).
 * Cada teste prepara o próprio pré-requisito, então também pode ser rodado sozinho pela IDE.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class UatE2ETestBase extends E2ETestBase {

    protected static final String EMAIL_UAT = "cleber@autoeletrica.test";
    protected static final String SENHA_UAT = "vastiny2026";

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    protected void entrarComContaDaPlanilha() throws Exception {
        if (usuarioRepository.findByEmail(EMAIL_UAT).isEmpty()) {
            usuarioRepository.save(new Usuario(null, "Cleber", EMAIL_UAT, passwordEncoder.encode(SENHA_UAT), LocalDateTime.now()));
        }
        token = login(EMAIL_UAT, SENHA_UAT);
    }

    private List<Map<String, Object>> listar(String rota) throws Exception {
        return ler(chamar(get(rota)).andExpect(status().isOk()).andReturn(), "$");
    }

    /** Categoria pelo nome; cria com critérios padrão se ainda não existir. */
    protected Integer categoria(String nome) throws Exception {
        for (Map<String, Object> c : listar("/categorias")) {
            if (nome.equals(c.get("nome"))) {
                return (Integer) c.get("id");
            }
        }
        return criarCategoria(nome);
    }

    /** Cliente pelo nome; cria se ainda não existir. */
    protected Integer cliente(String nome, String telefone, String tipo) throws Exception {
        for (Map<String, Object> c : listar("/clientes")) {
            if (nome.equals(c.get("nome"))) {
                return (Integer) c.get("id");
            }
        }
        return ler(chamar(post("/clientes"), "{\"nome\":\"%s\",\"telefone\":\"%s\",\"tipo\":\"%s\"}".formatted(nome, telefone, tipo))
                .andExpect(status().isCreated()).andReturn(), "$.id");
    }

    /** Produto ativo que tem o código; null se não existir. */
    @SuppressWarnings("unchecked")
    protected Map<String, Object> produtoPorCodigo(String codigo) throws Exception {
        for (Map<String, Object> p : listar("/produtos")) {
            if (((List<String>) p.get("codigos")).contains(codigo)) {
                return p;
            }
        }
        return null;
    }

    protected int quantidade(Integer produtoId) throws Exception {
        return ler(chamar(get("/produtos/" + produtoId)).andExpect(status().isOk()).andReturn(), "$.quantidade");
    }

    /** Tira o produto do catálogo, se existir (pré-requisito "o produto de teste ainda não existe"). */
    protected void removerProduto(String codigo) throws Exception {
        Map<String, Object> existente = produtoPorCodigo(codigo);
        if (existente != null) {
            chamar(delete("/produtos/" + existente.get("id"))).andExpect(status().isNoContent());
        }
    }

    /**
     * Produto BZ-001 da planilha (Buzina Caracol 12V Grave/Aguda (par): compra 62,00, empresa 78,74,
     * consumidor 89,90) com o saldo pedido.
     */
    protected Integer bz001ComSaldo(int saldo) throws Exception {
        String json = """
                {"descricao":"Buzina Caracol 12V Grave/Aguda (par)","codigos":["BZ-001","CARACOL-12V"],
                 "categoriaId":%d,"valorCompra":62.00,"precoEmpresa":78.74,"precoConsumidor":89.90,"quantidade":%d}
                """.formatted(categoria("Buzinas"), saldo);
        return produtoComSaldo("BZ-001", json, saldo);
    }

    /** Produto com o saldo pedido: cadastra se não existir; se existir, acerta por entrada/saída, como no sistema. */
    protected Integer produtoComSaldo(String codigo, String cadastro, int saldo) throws Exception {
        Map<String, Object> existente = produtoPorCodigo(codigo);
        if (existente == null) {
            return ler(chamar(post("/produtos"), cadastro).andExpect(status().isCreated()).andReturn(), "$.id");
        }
        Integer id = (Integer) existente.get("id");
        int atual = quantidade(id);
        if (atual < saldo) {
            chamar(post("/produtos/" + id + "/entradas"), "{\"quantidade\":%d}".formatted(saldo - atual))
                    .andExpect(status().isOk());
        } else if (atual > saldo) {
            chamar(post("/produtos/" + id + "/saidas"),
                    "{\"quantidade\":%d,\"justificativa\":\"Preparação do teste UAT\"}".formatted(atual - saldo))
                    .andExpect(status().isOk());
        }
        return id;
    }
}
