package ruth.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ruth.demo.model.Pagamento;

import java.util.List;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Integer> {
    List<Pagamento> findByUsuarioId(Integer usuarioId);
    List<Pagamento> findByStatus(String status);
}