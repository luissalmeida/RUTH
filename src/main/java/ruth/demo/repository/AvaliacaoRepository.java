package ruth.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ruth.demo.model.Avaliacao;

import java.util.List;

@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Integer> {
    List<Avaliacao> findByUsuarioId(Integer usuarioId);
    List<Avaliacao> findByRefeicaoIgnoreCase(String refeicao);
}