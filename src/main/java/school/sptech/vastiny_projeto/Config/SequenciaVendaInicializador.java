package school.sptech.vastiny_projeto.Config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.vastiny_projeto.Repository.SequenciaVendaRepository;
import school.sptech.vastiny_projeto.Repository.VendaRepository;
import school.sptech.vastiny_projeto.entity.SequenciaVenda;

/**
 * Ao subir, garante a linha do contador de vendas e que ele nunca fica atrás do maior número já usado
 * (por exemplo, depois de carregar vendas pelo data.sql).
 */
@Component
public class SequenciaVendaInicializador implements ApplicationRunner {

    private final SequenciaVendaRepository sequenciaVendaRepository;
    private final VendaRepository vendaRepository;

    public SequenciaVendaInicializador(SequenciaVendaRepository sequenciaVendaRepository, VendaRepository vendaRepository) {
        this.sequenciaVendaRepository = sequenciaVendaRepository;
        this.vendaRepository = vendaRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int maior = this.vendaRepository.maiorNumero();
        SequenciaVenda sequencia = this.sequenciaVendaRepository.findById(SequenciaVenda.ID_UNICO)
                .orElseGet(() -> new SequenciaVenda(SequenciaVenda.ID_UNICO, 0));
        if (sequencia.getUltimoNumero() == null || sequencia.getUltimoNumero() < maior) {
            sequencia.setUltimoNumero(maior);
        }
        this.sequenciaVendaRepository.save(sequencia);
    }
}
