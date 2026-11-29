package school.sptech.vastiny_projeto.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import school.sptech.vastiny_projeto.Service.ArmazenamentoImagem;

import java.util.Map;

@Tag(name = "Imagens", description = "Envio das fotos dos produtos")
@RestController
@RequestMapping("/imagens")
public class ImagemController {

    private final ArmazenamentoImagem armazenamento;

    public ImagemController(ArmazenamentoImagem armazenamento) {
        this.armazenamento = armazenamento;
    }

    @Operation(summary = "Enviar imagem", description = "Recebe o arquivo no campo multipart `arquivo` (JPG, PNG ou WebP, até 2 MB) e devolve o endereço para guardar no produto.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> enviar(@RequestParam(value = "arquivo", required = false) MultipartFile arquivo) {
        String url = this.armazenamento.salvar(arquivo);
        return ResponseEntity.status(201).body(Map.of("url", url));
    }
}
