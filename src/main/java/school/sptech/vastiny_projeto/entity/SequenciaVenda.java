package school.sptech.vastiny_projeto.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Contador do número da venda: uma única linha (id = 1). Lida com trava ao finalizar, para duas
 * finalizações ao mesmo tempo nunca receberem o mesmo número.
 */
@Entity
public class SequenciaVenda {

    public static final Integer ID_UNICO = 1;

    @Id
    private Integer id;

    private Integer ultimoNumero;

    public SequenciaVenda() {
    }

    public SequenciaVenda(Integer id, Integer ultimoNumero) {
        this.id = id;
        this.ultimoNumero = ultimoNumero;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUltimoNumero() { return ultimoNumero; }
    public void setUltimoNumero(Integer ultimoNumero) { this.ultimoNumero = ultimoNumero; }
}
