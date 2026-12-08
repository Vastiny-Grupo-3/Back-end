package school.sptech.vastiny_projeto.Service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArmazenamentoImagemLocalTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 0};

    @TempDir
    Path pastaTemporaria;

    private ArmazenamentoImagemLocal armazenamento;

    @BeforeEach
    void setUp() {
        armazenamento = new ArmazenamentoImagemLocal(pastaTemporaria.toString());
    }

    private MockMultipartFile arquivo(String nome, String tipo, byte[] conteudo) {
        return new MockMultipartFile("arquivo", nome, tipo, conteudo);
    }

    private void assertInvalida(MockMultipartFile arquivo, String mensagem) {
        assertThatThrownBy(() -> armazenamento.salvar(arquivo))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage(mensagem)
                .satisfies(e -> assertThat(((ValidacaoException) e).getCampo()).isEqualTo("arquivo"));
    }

    @Test
    @DisplayName("a pasta das fotos fica em <uploads.dir>/produtos")
    void pasta() {
        assertThat(armazenamento.getPasta()).isEqualTo(pastaTemporaria.toAbsolutePath().normalize().resolve("produtos"));
    }

    @Test
    @DisplayName("salva PNG, JPG e WebP válidos com nome aleatório e devolve o endereço público")
    void salvaImagensValidas() throws Exception {
        String png = armazenamento.salvar(arquivo("foto.PNG", "image/png", PNG));
        String jpg = armazenamento.salvar(arquivo("foto.jpeg", "image/jpeg", JPG));
        String webp = armazenamento.salvar(arquivo(null, "IMAGE/WEBP", WEBP));

        assertThat(png).startsWith("/uploads/produtos/").endsWith(".png").doesNotContain("foto");
        assertThat(jpg).endsWith(".jpg");
        assertThat(webp).endsWith(".webp");
        Path gravado = armazenamento.getPasta().resolve(png.substring("/uploads/produtos/".length()));
        assertThat(Files.readAllBytes(gravado)).isEqualTo(PNG);
    }

    @Test
    @DisplayName("aceita arquivo sem extensão no nome quando o conteúdo confere")
    void semExtensao() {
        assertThat(armazenamento.salvar(arquivo("foto", "image/png", PNG))).endsWith(".png");
    }

    @Test
    @DisplayName("recusa arquivo nulo ou vazio")
    void vazio() {
        assertThatThrownBy(() -> armazenamento.salvar(null)).hasMessage("Envie uma imagem.");
        assertInvalida(arquivo("a.png", "image/png", new byte[0]), "Envie uma imagem.");
    }

    @Test
    @DisplayName("recusa imagem acima de 2 MB")
    void grande() {
        byte[] grande = new byte[(int) ArmazenamentoImagemLocal.TAMANHO_MAXIMO + 1];
        System.arraycopy(PNG, 0, grande, 0, PNG.length);
        assertInvalida(arquivo("a.png", "image/png", grande), "A imagem deve ter no máximo 2 MB.");
    }

    @Test
    @DisplayName("recusa tipo não aceito, tipo ausente, extensão errada e conteúdo que não confere")
    void formatosInvalidos() {
        String msg = "Escolha uma imagem JPG, PNG ou WebP.";
        assertInvalida(arquivo("a.gif", "image/gif", PNG), msg);
        assertInvalida(arquivo("a.png", null, PNG), msg);
        assertInvalida(arquivo("a.exe", "image/png", PNG), msg);
        assertInvalida(arquivo("a.png", "image/png", JPG), msg);
        assertInvalida(arquivo("a.jpg", "image/jpeg", PNG), msg);
        assertInvalida(arquivo("a.webp", "image/webp", PNG), msg);
        assertInvalida(arquivo("a.png", "image/png", new byte[]{1, 2}), msg);
    }
}
