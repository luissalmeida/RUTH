package ruth.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ruth.demo.dto.AvaliacaoRequest;
import ruth.demo.exception.RecursoNaoEncontradoException;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Avaliacao;
import ruth.demo.model.Ticket;
import ruth.demo.model.Usuario;
import ruth.demo.repository.AvaliacaoRepository;
import ruth.demo.repository.TicketRepository;

@Service
@RequiredArgsConstructor
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final TicketRepository ticketRepository;
    private final UsuarioService usuarioService;

    @Transactional
    public Avaliacao registrar(AvaliacaoRequest request) {
        if (request.usuarioId() == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório.");
        }
        if (request.refeicao() == null || request.refeicao().isBlank()) {
            throw new RegraNegocioException("Selecione a refeição avaliada (Café, Almoço ou Janta).");
        }
        if (request.nota() == null || request.nota() < 1 || request.nota() > 5) {
            throw new RegraNegocioException("A nota da avaliação deve estar entre 1 e 5.");
        }

        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());
        String refeicaoNormalizada = request.refeicao().trim().toUpperCase();

        validarTicketPagoParaRefeicao(usuario.getId(), refeicaoNormalizada);

        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setUsuario(usuario);
        avaliacao.setRefeicao(refeicaoNormalizada);
        avaliacao.setNota(request.nota());
        avaliacao.setComentario(request.comentario() != null ? request.comentario().trim() : null);

        return avaliacaoRepository.save(avaliacao);
    }

    @Transactional
    public Avaliacao atualizar(Integer id, AvaliacaoRequest request) {
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada com ID: " + id));

        if (request.nota() == null || request.nota() < 1 || request.nota() > 5) {
            throw new RegraNegocioException("A nota da avaliação deve estar entre 1 e 5.");
        }

        if (request.refeicao() != null && !request.refeicao().isBlank()) {
            String novaRefeicao = request.refeicao().trim().toUpperCase();
            validarTicketPagoParaRefeicao(avaliacao.getUsuario().getId(), novaRefeicao);
            avaliacao.setRefeicao(novaRefeicao);
        }

        avaliacao.setNota(request.nota());
        avaliacao.setComentario(request.comentario() != null ? request.comentario().trim() : null);

        return avaliacaoRepository.save(avaliacao);
    }

    @Transactional
    public void excluir(Integer id) {
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada com ID: " + id));
        avaliacaoRepository.delete(avaliacao);
    }

    public List<Avaliacao> listarTodas() {
        return avaliacaoRepository.findAll();
    }

    public List<Avaliacao> listarPorUsuario(Integer usuarioId) {
        return avaliacaoRepository.findByUsuarioId(usuarioId);
    }

    private void validarTicketPagoParaRefeicao(Integer usuarioId, String refeicaoNormalizada) {
        List<Ticket> ticketsDoUsuario = ticketRepository.findByUsuarioId(usuarioId);
        boolean possuiTicketPago = ticketsDoUsuario.stream()
                .anyMatch(t -> refeicaoNormalizada.equalsIgnoreCase(t.getRefeicao())
                        && t.getPagamento() != null
                        && "APROVADO".equalsIgnoreCase(t.getPagamento().getStatus()));

        if (!possuiTicketPago) {
            throw new RegraNegocioException(
                    "Você só pode avaliar refeições (" + refeicaoNormalizada + ") para as quais possui ticket pago."
            );
        }
    }
}