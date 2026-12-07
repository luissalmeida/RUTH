package ruth.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ruth.demo.model.Ticket;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    Optional<Ticket> findByQrCode(String qrCode);
    Optional<Ticket> findByPagamentoId(Integer pagamentoId);
    List<Ticket> findByUsuarioId(Integer usuarioId);
}