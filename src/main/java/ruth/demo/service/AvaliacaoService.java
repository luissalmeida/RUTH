package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ruth.demo.dto.AvaliacaoRequest;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Avaliacao;
import ruth.demo.model.Ticket;
import ruth.demo.model.Usuario;
import ruth.demo.repository.AvaliacaoRepository;
import ruth.demo.repository.TicketRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final TicketRepository ticketRepository;
    private final UsuarioService usuarioService;

    public Avaliacao registrar(AvaliacaoRequest request) {
        if (request.usuarioId() == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório.");
        }
        if (request.refeicao() == null || request.refeicao().isBlank()) {
            throw new RegraNegocioException("A refeição avaliada é obrigatória (ALMOCO ou JANTAR).");
        }
        if (request.nota() == null || request.nota() < 1 || request.nota() > 5) {
            throw new RegraNegocioException("A nota da avaliação deve estar entre 1 e 5.");
        }

        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
        String refeicaoNormalizada = request.refeicao().trim().toUpperCase();

        // Regra RU-005: Usuário só pode avaliar refeições para as quais teve ticket pago/emitido
        List<Ticket> ticketsDoUsuario = ticketRepository.findByUsuarioId(usuario.getId());
        boolean possuiTicketPagoParaRefeicao = ticketsDoUsuario.stream()
                .anyMatch(t -> refeicaoNormalizada.equalsIgnoreCase(t.getRefeicao())
                        && t.getPagamento() != null
                        && "APROVADO".equalsIgnoreCase(t.getPagamento().getStatus()));

        if (!possuiTicketPagoParaRefeicao) {
            throw new RegraNegocioException(
                    "RU-005: Você só pode avaliar refeições (" + refeicaoNormalizada + ") para as quais possui ticket pago."
            );
        }

        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setUsuario(usuario);
        avaliacao.setRefeicao(refeicaoNormalizada);
        avaliacao.setNota(request.nota());
        avaliacao.setComentario(request.comentario() != null ? request.comentario().trim() : null);

        return avaliacaoRepository.save(avaliacao);
    }

    public List<Avaliacao> listarTodas() {
        return avaliacaoRepository.findAll();
    }

    public List<Avaliacao> listarPorUsuario(Integer usuarioId) {
        return avaliacaoRepository.findByUsuarioId(usuarioId);
    }
}