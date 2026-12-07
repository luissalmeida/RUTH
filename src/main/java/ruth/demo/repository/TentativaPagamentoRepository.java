package ruth.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ruth.demo.model.TentativaPagamento;

import java.util.List;

@Repository
public interface TentativaPagamentoRepository extends JpaRepository<TentativaPagamento, Integer> {
    List<TentativaPagamento> findByPagamentoId(Integer pagamentoId);
}