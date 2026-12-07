package ruth.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ruth.demo.model.Cardapio;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CardapioRepository extends JpaRepository<Cardapio, Integer> {
    List<Cardapio> findByDataOrderByHorarioAsc(LocalDate data);
}