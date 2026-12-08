package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import school.sptech.vastiny_projeto.DTO.Auth.AuthResponseDto;
import school.sptech.vastiny_projeto.Exception.CredenciaisInvalidasException;
import school.sptech.vastiny_projeto.Repository.UsuarioRepository;
import school.sptech.vastiny_projeto.Security.JwtService;
import school.sptech.vastiny_projeto.entity.Usuario;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private AuthService service;

    private Usuario login(String email, String senha) {
        return new Usuario(null, null, email, senha, null);
    }

    @Test
    @DisplayName("login com e-mail e senha certos devolve o token e os dados do usuário")
    void loginOk() {
        Usuario banco = new Usuario(1, "Admin", "admin@vastiny.com", "hash", null);
        when(usuarioRepository.findByEmail("admin@vastiny.com")).thenReturn(Optional.of(banco));
        when(passwordEncoder.matches("Vastiny123", "hash")).thenReturn(true);
        when(jwtService.gerarToken(banco)).thenReturn("TOKEN");

        AuthResponseDto resposta = service.login(login("admin@vastiny.com", "Vastiny123"));

        assertThat(resposta.getToken()).isEqualTo("TOKEN");
        assertThat(resposta.getUsuario().getId()).isEqualTo(1);
        assertThat(resposta.getUsuario().getNome()).isEqualTo("Admin");
        assertThat(resposta.getUsuario().getEmail()).isEqualTo("admin@vastiny.com");
    }

    @Test
    @DisplayName("login com e-mail inexistente lança credenciais inválidas")
    void loginEmailInexistente() {
        when(usuarioRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(login("x@x.com", "qualquer")))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Credenciais inválidas!");
        verify(jwtService, never()).gerarToken(any());
    }

    @Test
    @DisplayName("login com senha errada lança credenciais inválidas")
    void loginSenhaErrada() {
        when(usuarioRepository.findByEmail("admin@vastiny.com"))
                .thenReturn(Optional.of(new Usuario(1, "Admin", "admin@vastiny.com", "hash", null)));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login(login("admin@vastiny.com", "errada")))
                .isInstanceOf(CredenciaisInvalidasException.class);
        verify(jwtService, never()).gerarToken(any());
    }
}
