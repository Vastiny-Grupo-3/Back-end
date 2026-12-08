package school.sptech.vastiny_projeto.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("E2E - Conta do usuário")
class UsuarioE2ETest extends E2ETestBase {

    @Test
    @DisplayName("GET /usuarios/me devolve a conta do token")
    void minhaConta() throws Exception {
        chamar(get("/usuarios/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    @DisplayName("cadastrar conta nova (logado), entrar com ela, editar nome/e-mail/senha e excluir")
    void cicloDaConta() throws Exception {
        String email = unico("mariana") + "@vastiny.com";
        chamar(post("/usuarios"), "{\"nome\":\"Mariana\",\"email\":\"%s\",\"senha\":\"Senha123\"}".formatted(email))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.senha").doesNotExist());

        // a conta nova entra com a própria senha
        token = login(email, "Senha123");

        String novoEmail = unico("mari") + "@vastiny.com";
        chamar(put("/usuarios/me"), "{\"nome\":\" Mariana S \",\"email\":\"%s\",\"senhaAtual\":\"Senha123\",\"novaSenha\":\"NovaSenha1\"}".formatted(novoEmail))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mariana S"))
                .andExpect(jsonPath("$.email").value(novoEmail));
        token = login(novoEmail, "NovaSenha1");

        chamar(put("/usuarios/me"), "{\"nome\":\"M\",\"email\":\"%s\",\"senhaAtual\":\"errada\",\"novaSenha\":\"OutraSenha1\"}".formatted(novoEmail))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.senhaAtual").value("A senha atual não confere."));
        chamar(put("/usuarios/me"), "{\"nome\":\"M\",\"email\":\"%s\"}".formatted(EMAIL))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.email").value("Este e-mail já está em uso."));

        chamar(delete("/usuarios/me"), "{\"senhaAtual\":\"errada\"}").andExpect(status().isBadRequest());
        chamar(delete("/usuarios/me"), "{\"senhaAtual\":\"NovaSenha1\"}").andExpect(status().isNoContent());

        // o token da conta excluída não vale mais e o login falha
        chamar(get("/usuarios/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"NovaSenha1\"}".formatted(novoEmail)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("cadastro com e-mail repetido 409, senha fraca e e-mail inválido 400, sem login 401")
    void validacoesCadastro() throws Exception {
        chamar(post("/usuarios"), "{\"nome\":\"Outro\",\"email\":\"%s\",\"senha\":\"Senha123\"}".formatted(EMAIL))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros.email").value("Email já cadastrado em outro login"));
        chamar(post("/usuarios"), "{\"nome\":\"\",\"email\":\"nao-e-email\",\"senha\":\"abc\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists())
                .andExpect(jsonPath("$.erros.email").value("Informe um e-mail válido"))
                .andExpect(jsonPath("$.erros.senha").value("A senha não atende aos requesitos de segurança."));
        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"email\":\"x@x.com\",\"senha\":\"Senha123\"}"))
                .andExpect(status().isUnauthorized());
        chamar(delete("/usuarios/me"), "{\"senhaAtual\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.senhaAtual").value("Informe a senha atual."));
    }
}
