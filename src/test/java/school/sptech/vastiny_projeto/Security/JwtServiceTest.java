package school.sptech.vastiny_projeto.Security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import school.sptech.vastiny_projeto.entity.Usuario;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SEGREDO = "chave-de-teste-do-vastiny-com-mais-de-32-caracteres";

    private JwtService jwtService;

    private JwtService criar(String segredo, long minutos) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "segredo", segredo);
        ReflectionTestUtils.setField(service, "expiracaoMinutos", minutos);
        return service;
    }

    @BeforeEach
    void setUp() {
        jwtService = criar(SEGREDO, 120L);
    }

    @Test
    @DisplayName("gerarToken cria token válido com id, nome e e-mail do usuário")
    void gerarEValidar() {
        String token = jwtService.gerarToken(new Usuario(7, "Ana", "ana@vastiny.com", "h", null));

        assertThat(jwtService.tokenValido(token)).isTrue();
        assertThat(jwtService.extrairId(token)).isEqualTo(7);
        assertThat(jwtService.extrairClaims(token).get("nome")).isEqualTo("Ana");
        assertThat(jwtService.extrairClaims(token).get("email")).isEqualTo("ana@vastiny.com");
        assertThat(jwtService.extrairClaims(token).getExpiration()).isAfter(jwtService.extrairClaims(token).getIssuedAt());
    }

    @Test
    @DisplayName("token malformado, vazio ou assinado com outra chave é inválido")
    void tokenInvalido() {
        String deOutraChave = criar("outra-chave-secreta-com-mais-de-32-caracteres!!", 120L)
                .gerarToken(new Usuario(1, "X", "x@x.com", "h", null));

        assertThat(jwtService.tokenValido("abc.def.ghi")).isFalse();
        assertThat(jwtService.tokenValido("")).isFalse();
        assertThat(jwtService.tokenValido(deOutraChave)).isFalse();
    }

    @Test
    @DisplayName("token expirado é inválido")
    void tokenExpirado() {
        String expirado = criar(SEGREDO, -1L).gerarToken(new Usuario(1, "X", "x@x.com", "h", null));
        assertThat(jwtService.tokenValido(expirado)).isFalse();
    }
}
