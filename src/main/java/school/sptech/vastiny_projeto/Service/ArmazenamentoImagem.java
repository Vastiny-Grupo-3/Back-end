package school.sptech.vastiny_projeto.Service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Onde as fotos dos produtos ficam guardadas. Hoje em disco (ArmazenamentoImagemLocal); para trocar
 * por nuvem (S3, Azure Blob, Cloudinary) basta outra implementação, sem mudar a rota nem o formato.
 */
public interface ArmazenamentoImagem {

    /** Valida e grava a imagem; devolve o endereço público relativo (ex.: /uploads/produtos/uuid.png). */
    String salvar(MultipartFile arquivo);
}
