package school.sptech.vastiny_projeto.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import school.sptech.vastiny_projeto.Exception.ValidacaoException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Grava as fotos em `<uploads.dir>/produtos/` com nome aleatório (UUID + extensão); o nome enviado
 * pelo usuário nunca é usado. Aceita JPG, PNG e WebP até 2 MB e confere os bytes iniciais do arquivo
 * (não basta o tipo declarado pelo navegador).
 */
@Service
public class ArmazenamentoImagemLocal implements ArmazenamentoImagem {

    public static final long TAMANHO_MAXIMO = 2L * 1024 * 1024;

    private static final Map<String, String> EXTENSAO_POR_TIPO = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp"
    );

    private final Path pasta;

    public ArmazenamentoImagemLocal(@Value("${uploads.dir:./uploads}") String uploadsDir) {
        this.pasta = Path.of(uploadsDir).toAbsolutePath().normalize().resolve("produtos");
    }

    @Override
    public String salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ValidacaoException("Envie uma imagem.", "arquivo");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new ValidacaoException("A imagem deve ter no máximo 2 MB.", "arquivo");
        }
        String tipo = arquivo.getContentType() == null ? "" : arquivo.getContentType().toLowerCase(Locale.ROOT);
        String extensao = EXTENSAO_POR_TIPO.get(tipo);
        if (extensao == null || !extensaoAceita(arquivo.getOriginalFilename()) || !conteudoConfere(arquivo, extensao)) {
            throw new ValidacaoException("Escolha uma imagem JPG, PNG ou WebP.", "arquivo");
        }

        String nome = UUID.randomUUID() + "." + extensao;
        try {
            Files.createDirectories(this.pasta);
            try (InputStream entrada = arquivo.getInputStream()) {
                Files.copy(entrada, this.pasta.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível gravar a imagem.", e);
        }
        return "/uploads/produtos/" + nome;
    }

    private boolean extensaoAceita(String nomeOriginal) {
        if (nomeOriginal == null || !nomeOriginal.contains(".")) {
            return true; // sem extensão no nome: vale a conferência do conteúdo
        }
        String extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return Arrays.asList("jpg", "jpeg", "png", "webp").contains(extensao);
    }

    /** Assinatura dos primeiros bytes: JPEG (FF D8 FF), PNG (89 50 4E 47) ou WebP ("RIFF" ... "WEBP"). */
    private boolean conteudoConfere(MultipartFile arquivo, String extensao) {
        byte[] inicio = new byte[12];
        try (InputStream entrada = arquivo.getInputStream()) {
            int lidos = entrada.readNBytes(inicio, 0, inicio.length);
            if (lidos < 4) {
                return false;
            }
        } catch (IOException e) {
            return false;
        }
        return switch (extensao) {
            case "jpg" -> (inicio[0] & 0xFF) == 0xFF && (inicio[1] & 0xFF) == 0xD8 && (inicio[2] & 0xFF) == 0xFF;
            case "png" -> (inicio[0] & 0xFF) == 0x89 && inicio[1] == 'P' && inicio[2] == 'N' && inicio[3] == 'G';
            case "webp" -> inicio[0] == 'R' && inicio[1] == 'I' && inicio[2] == 'F' && inicio[3] == 'F'
                    && inicio[8] == 'W' && inicio[9] == 'E' && inicio[10] == 'B' && inicio[11] == 'P';
            default -> false;
        };
    }

    public Path getPasta() {
        return this.pasta;
    }
}
