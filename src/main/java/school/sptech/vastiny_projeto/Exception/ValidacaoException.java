package school.sptech.vastiny_projeto.Exception;

import java.util.LinkedHashMap;
import java.util.Map;

/** Regra de negócio quebrada em um ou mais campos: responde 400 { erros: { campo: mensagem } }. */
public class ValidacaoException extends RuntimeException {

    private final Map<String, String> erros;

    public ValidacaoException(String message, String campo) {
        super(message);
        this.erros = Map.of(campo, message);
    }

    public ValidacaoException(Map<String, String> erros) {
        super(erros.values().stream().findFirst().orElse("Dados inválidos."));
        this.erros = new LinkedHashMap<>(erros);
    }

    public String getCampo() {
        return erros.keySet().stream().findFirst().orElse(null);
    }

    public Map<String, String> getErros() {
        return erros;
    }
}
