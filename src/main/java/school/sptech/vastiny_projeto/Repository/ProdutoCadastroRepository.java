package school.sptech.vastiny_projeto.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import school.sptech.vastiny_projeto.entity.ProdutoCadastro;

import java.util.List;

@Repository
public interface ProdutoCadastroRepository extends JpaRepository<ProdutoCadastro, Integer> {

    List<ProdutoCadastro> findAllByOrderByIdAsc();
}
