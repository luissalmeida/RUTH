package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ruth.demo.exception.RecursoNaoEncontradoException;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Administrador;
import ruth.demo.model.Pagamento;
import ruth.demo.model.Ticket;
import ruth.demo.repository.AdministradorRepository;
import ruth.demo.repository.TicketRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final AdministradorRepository administradorRepository;

    @Transactional
    public Ticket gerarTicketParaPagamento(Pagamento pagamento, String refeicao) {
        if (!"APROVADO".equalsIgnoreCase(pagamento.getStatus())) {
            throw new RegraNegocioException("O ticket só pode ser emitido após a aprovação do pagamento (RF-004).");
        }
        if (ticketRepository.findByPagamentoId(pagamento.getId()).isPresent()) {
            throw new RegraNegocioException("Já existe um ticket emitido para este pagamento.");
        }

        String tipoRefeicao = (refeicao == null || refeicao.isBlank()) ? "ALMOCO" : refeicao.trim().toUpperCase();

        Ticket ticket = new Ticket();
        ticket.setUsuario(pagamento.getUsuario());
        ticket.setPagamento(pagamento);
        ticket.setRefeicao(tipoRefeicao);
        ticket.setQrCode("RUTH-" + UUID.randomUUID());
        ticket.setStatus("ATIVO");
        ticket.setValidade(LocalDateTime.now().plusHours(12));

        return ticketRepository.save(ticket);
    }

    public List<Ticket> listarPorUsuario(Integer usuarioId) {
        return ticketRepository.findByUsuarioId(usuarioId);
    }

    public Ticket buscarPorQrCode(String qrCode) {
        return ticketRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ticket não encontrado para o QR Code informado."));
    }

    @Transactional(noRollbackFor = RegraNegocioException.class)
    public Ticket validarTicket(String qrCode, Integer administradorId) {
        if (qrCode == null || qrCode.isBlank()) {
            throw new RegraNegocioException("O código QR Code é obrigatório.");
        }
        if (administradorId == null) {
            throw new RegraNegocioException("O ID do administrador/operador é obrigatório.");
        }

        Ticket ticket = buscarPorQrCode(qrCode.trim());
        Administrador admin = administradorRepository.findById(administradorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Administrador não encontrado com ID: " + administradorId));

        if (!Boolean.TRUE.equals(admin.getStatus())) {
            throw new RegraNegocioException("Este administrador está inativo e não pode validar tickets.");
        }
        if ("VALIDADO".equalsIgnoreCase(ticket.getStatus())) {
            throw new RegraNegocioException("Este ticket já foi validado anteriormente em " + ticket.getDataValidacao());
        }
        if ("EXPIRADO".equalsIgnoreCase(ticket.getStatus()) || LocalDateTime.now().isAfter(ticket.getValidade())) {
            ticket.setStatus("EXPIRADO");
            ticketRepository.save(ticket);
            throw new RegraNegocioException("Este ticket está expirado e não pode ser utilizado.");
        }

        ticket.setStatus("VALIDADO");
        ticket.setAdministrador(admin);
        ticket.setDataValidacao(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }
}