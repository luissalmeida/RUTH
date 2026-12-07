package ruth.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ruth.demo.model.Reclamacao;

import java.util.List;

@Repository
public interface ReclamacaoRepository extends JpaRepository<Reclamacao, Integer> {
    List<Reclamacao> findByUsuarioId(Integer usuarioId);
}