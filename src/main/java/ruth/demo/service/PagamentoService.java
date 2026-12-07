package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ruth.demo.dto.ConfirmarPagamentoRequest;
import ruth.demo.dto.IniciarPagamentoRequest;
import ruth.demo.exception.RecursoNaoEncontradoException;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Pagamento;
import ruth.demo.model.TentativaPagamento;
import ruth.demo.model.Ticket;
import ruth.demo.model.Usuario;
import ruth.demo.repository.PagamentoRepository;
import ruth.demo.repository.TentativaPagamentoRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final TentativaPagamentoRepository tentativaPagamentoRepository;
    private final UsuarioService usuarioService;
    private final TicketService ticketService;

    @Transactional
    public Map<String, Object> iniciarPagamento(IniciarPagamentoRequest request) {
        if (request.usuarioId() == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório.");
        }
        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
        String metodo = validarMetodo(request.metodo());
        String refeicao = (request.refeicao() == null || request.refeicao().isBlank())
                ? "ALMOCO" : request.refeicao().trim().toUpperCase();

        BigDecimal valor = usuarioService.calcularValorTicket(usuario.getBeneficio());

        Pagamento pagamento = new Pagamento();
        pagamento.setUsuario(usuario);
        pagamento.setValor(valor);
        pagamento.setMetodo(metodo);
        pagamento.setData(LocalDateTime.now());

        // Se o usuário é isento (PRAE = R$ 0,00), aprova e emite o ticket imediatamente
        if (valor.compareTo(BigDecimal.ZERO) == 0) {
            pagamento.setStatus("APROVADO");
            pagamento = pagamentoRepository.save(pagamento);
            registrarTentativa(pagamento, "APROVADA", "Isenção integral via benefício PRAE.");

            Ticket ticket = ticketService.gerarTicketParaPagamento(pagamento, refeicao);
            Map<String, Object> resposta = new HashMap<>();
            resposta.put("pagamento", pagamento);
            resposta.put("ticket", ticket);
            resposta.put("mensagem", "Benefício PRAE aplicado. Ticket emitido imediatamente.");
            return resposta;
        }

        pagamento.setStatus("PENDENTE");
        pagamento = pagamentoRepository.save(pagamento);
        registrarTentativa(pagamento, "INICIADA", "Cobrança gerada via " + metodo + ". Expira em 10 minutos.");

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("pagamento", pagamento);
        resposta.put("expiraEm", pagamento.getData().plusMinutes(10));
        resposta.put("mensagem", "Pagamento iniciado. Confirme em até 10 minutos (RN-001).");
        return resposta;
    }

    @Transactional(noRollbackFor = RegraNegocioException.class)
    public Map<String, Object> confirmarPagamento(Integer pagamentoId, ConfirmarPagamentoRequest request) {
        Pagamento pagamento = buscarPorId(pagamentoId);

        if ("APROVADO".equalsIgnoreCase(pagamento.getStatus())) {
            throw new RegraNegocioException("Este pagamento já foi aprovado anteriormente.");
        }
        if ("EXPIRADO".equalsIgnoreCase(pagamento.getStatus())) {
            throw new RegraNegocioException("Este pagamento já está expirado.");
        }

        // Regra de Negócio RN-001: Expiração em 10 minutos
        if (LocalDateTime.now().isAfter(pagamento.getData().plusMinutes(10))) {
            pagamento.setStatus("EXPIRADO");
            pagamentoRepository.save(pagamento);
            registrarTentativa(pagamento, "EXPIRADA", "Tempo limite de 10 minutos excedido (RN-001).");
            throw new RegraNegocioException("O tempo limite de 10 minutos para pagamento expirou.");
        }

        if (request != null && Boolean.FALSE.equals(request.aprovado())) {
            pagamento.setStatus("RECUSADO");
            pagamentoRepository.save(pagamento);
            registrarTentativa(pagamento, "RECUSADA", "Transação recusada no processamento.");
            throw new RegraNegocioException("Pagamento recusado. Tente novamente dentro do prazo.");
        }

        pagamento.setStatus("APROVADO");
        pagamento = pagamentoRepository.save(pagamento);
        registrarTentativa(pagamento, "APROVADA", "Pagamento confirmado com sucesso via " + pagamento.getMetodo() + ".");

        String refeicao = (request != null && request.refeicao() != null) ? request.refeicao() : "ALMOCO";
        Ticket ticket = ticketService.gerarTicketParaPagamento(pagamento, refeicao);

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("pagamento", pagamento);
        resposta.put("ticket", ticket);
        resposta.put("mensagem", "Pagamento aprovado e ticket emitido com sucesso.");
        return resposta;
    }

    public Pagamento buscarPorId(Integer id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado com ID: " + id));
    }

    public List<Pagamento> listarPorUsuario(Integer usuarioId) {
        return pagamentoRepository.findByUsuarioId(usuarioId);
    }

    public List<TentativaPagamento> listarTentativas(Integer pagamentoId) {
        return tentativaPagamentoRepository.findByPagamentoId(pagamentoId);
    }

    private void registrarTentativa(Pagamento pagamento, String status, String detalhe) {
        TentativaPagamento tentativa = new TentativaPagamento();
        tentativa.setPagamento(pagamento);
        tentativa.setDataTentativa(LocalDateTime.now());
        tentativa.setStatus(status);
        tentativa.setDetalhe(detalhe);
        tentativaPagamentoRepository.save(tentativa);
    }

    private String validarMetodo(String metodo) {
        if (metodo == null || metodo.isBlank()) {
            throw new RegraNegocioException("O método de pagamento é obrigatório (PIX, CREDITO ou DEBITO).");
        }
        String upper = metodo.trim().toUpperCase();
        if (!upper.equals("PIX") && !upper.equals("CREDITO") && !upper.equals("DEBITO")) {
            throw new RegraNegocioException("Método inválido. Escolha PIX, CREDITO ou DEBITO.");
        }
        return upper;
    }
}