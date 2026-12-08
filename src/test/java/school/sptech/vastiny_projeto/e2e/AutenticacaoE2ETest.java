package school.sptech.vastiny_projeto.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("E2E - Autenticação e segurança")
class AutenticacaoE2ETest extends E2ETestBase {

    @Test
    @DisplayName("login correto devolve token e dados do usuário, sem a senha")
    void loginOk() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(EMAIL, SENHA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(not(emptyString())))
                .andExpect(jsonPath("$.usuario.email").value(EMAIL))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist());
    }

    @Test
    @DisplayName("login com senha errada ou e-mail inexistente responde 401")
    void loginInvalido() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"errada\"}".formatted(EMAIL)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Credenciais inválidas!"));
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ninguem@x.com\",\"senha\":\"x\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("login com campos em branco responde 400 com os campos")
    void loginEmBranco() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"\",\"senha\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.email").exists())
                .andExpect(jsonPath("$.erros.senha").exists());
    }

    @Test
    @DisplayName("JSON malformado responde 400 'Corpo da requisição inválido.'")
    void corpoInvalido() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("{nao e json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Corpo da requisição inválido."));
    }

    @Test
    @DisplayName("rota protegida sem token, com token inválido ou com outro esquema responde 401")
    void semToken() throws Exception {
        mockMvc.perform(get("/produtos")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/produtos").header("Authorization", "Bearer token.invalido.x"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/produtos").header("Authorization", "Basic abc"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("com token válido a rota protegida responde 200")
    void comToken() throws Exception {
        chamar(get("/produtos")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("preflight CORS do front (localhost:5173) é liberado")
    void cors() throws Exception {
        mockMvc.perform(options("/produtos")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk());
    }
}
