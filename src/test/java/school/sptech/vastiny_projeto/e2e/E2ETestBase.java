package school.sptech.vastiny_projeto.e2e;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.entity.Usuario;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes ponta a ponta: sobe a aplicação inteira (segurança, controllers, services, JPA) sobre
 * um H2 em memória e faz as chamadas HTTP pelo MockMvc, com login de verdade e token JWT.
 * Os dados ficam no banco entre os testes, então cada teste cria os seus com nomes/códigos únicos.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class E2ETestBase {

    protected static final String EMAIL = "e2e@vastiny.com";
    protected static final String SENHA = "Vastiny123";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    protected String token;

    @BeforeEach
    protected void entrar() throws Exception {
        if (usuarioRepository.findByEmail(EMAIL).isEmpty()) {
            usuarioRepository.save(new Usuario(null, "Usuário E2E", EMAIL, passwordEncoder.encode(SENHA), LocalDateTime.now()));
        }
        token = login(EMAIL, SENHA);
    }

    protected String login(String email, String senha) throws Exception {
        MvcResult r = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn();
        return ler(r, "$.token");
    }

    /** Requisição autenticada com o token do usuário E2E e corpo JSON. */
    protected ResultActions chamar(MockHttpServletRequestBuilder req, String json) throws Exception {
        req.header("Authorization", "Bearer " + token).characterEncoding(StandardCharsets.UTF_8);
        if (json != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(req);
    }

    protected ResultActions chamar(MockHttpServletRequestBuilder req) throws Exception {
        return chamar(req, null);
    }

    @SuppressWarnings("unchecked")
    protected <T> T ler(MvcResult resultado, String caminho) throws Exception {
        return (T) JsonPath.read(resultado.getResponse().getContentAsString(StandardCharsets.UTF_8), caminho);
    }

    protected static String unico(String prefixo) {
        return prefixo + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    protected Integer criarCategoria(String nome) throws Exception {
        MvcResult r = chamar(post("/categorias"),
                "{\"nome\":\"%s\",\"criterios\":{\"bom\":20,\"medio\":10,\"ruim\":5,\"critico\":2}}".formatted(nome))
                .andExpect(status().isCreated())
                .andReturn();
        return ler(r, "$.id");
    }

    protected Integer criarProduto(Integer categoriaId, String codigo, int quantidade) throws Exception {
        String json = """
                {"descricao":"Produto %s","codigos":["%s"],"categoriaId":%d,
                 "valorCompra":10.00,"precoEmpresa":15.00,"precoConsumidor":20.00,"quantidade":%d}
                """.formatted(codigo, codigo, categoriaId, quantidade);
        MvcResult r = chamar(post("/produtos"), json).andExpect(status().isCreated()).andReturn();
        return ler(r, "$.id");
    }

    protected Integer criarCliente(String nome, String tipo) throws Exception {
        MvcResult r = chamar(post("/clientes"),
                "{\"nome\":\"%s\",\"telefone\":\"(11) 90000-0000\",\"tipo\":\"%s\"}".formatted(nome, tipo))
                .andExpect(status().isCreated())
                .andReturn();
        return ler(r, "$.id");
    }
}
