package school.sptech.vastiny_projeto.e2e.uat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UAT 1 - Validar autenticação, acesso e encerramento de sessão")
class Uat01AutenticacaoE2ETest extends UatE2ETestBase {

    private ResultActions entrar(String email, String senha) throws Exception {
        return mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha)));
    }

    @Test
    @Order(1)
    @DisplayName("Id-01 Acesso com credenciais válidas")
    void id01() throws Exception {
        String tokenGerado = entrar(EMAIL_UAT, SENHA_UAT)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(not(emptyString())))
                .andExpect(jsonPath("$.usuario.email").value(EMAIL_UAT))
                .andReturn().getResponse().getContentAsString();
        token = com.jayway.jsonpath.JsonPath.read(tokenGerado, "$.token");
        // com o token o usuário acessa a área principal do sistema
        chamar(get("/usuarios/me")).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Cleber"));
    }

    @Test
    @Order(2)
    @DisplayName("Id-02 Acesso com senha inválida")
    void id02() throws Exception {
        entrar(EMAIL_UAT, "senhaErrada123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Credenciais inválidas!"))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    @Order(3)
    @DisplayName("Id-03 Acesso com campos vazios")
    void id03() throws Exception {
        entrar("", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.email").exists())
                .andExpect(jsonPath("$.erros.senha").exists())
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    @Order(4)
    @DisplayName("Id-04 Acesso com campo único vazio (e-mail)")
    void id04() throws Exception {
        entrar("", SENHA_UAT)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.email").exists())
                .andExpect(jsonPath("$.erros.senha").doesNotExist());
    }

    @Test
    @Order(5)
    @DisplayName("Id-05 Acesso com campo único vazio (senha)")
    void id05() throws Exception {
        entrar(EMAIL_UAT, "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.senha").exists())
                .andExpect(jsonPath("$.erros.email").doesNotExist());
    }
}
