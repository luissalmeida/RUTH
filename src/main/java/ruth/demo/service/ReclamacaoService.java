package ruth.demo.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ruth.demo.dto.ReclamacaoRequest;
import ruth.demo.exception.RecursoNaoEncontradoException;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Reclamacao;
import ruth.demo.model.Usuario;
import ruth.demo.repository.ReclamacaoRepository;

@Service
@RequiredArgsConstructor
public class ReclamacaoService {

    private final ReclamacaoRepository reclamacaoRepository;
    private final UsuarioService usuarioService;

    @Transactional
    public Reclamacao registrar(ReclamacaoRequest request) {
        if (request.usuarioId() == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório para registrar um relato.");
        }
        if (request.descricao() == null || request.descricao().isBlank()) {
            throw new RegraNegocioException("A descrição do relato é obrigatória.");
        }

        Usuario usuario = usuarioService.buscarPorId(request.usuarioId());

        Reclamacao reclamacao = new Reclamacao();
        reclamacao.setUsuario(usuario);
        reclamacao.setData(request.data() != null ? request.data() : LocalDate.now());
        reclamacao.setHorario(request.horario() != null ? request.horario() : LocalTime.now());
        reclamacao.setMidia(request.midia() != null ? request.midia().trim() : null);
        reclamacao.setDescricao(request.descricao().trim());

        return reclamacaoRepository.save(reclamacao);
    }

    @Transactional
    public Reclamacao atualizar(Integer id, ReclamacaoRequest request) {
        Reclamacao reclamacao = reclamacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Relato não encontrado com ID: " + id));

        if (request.descricao() == null || request.descricao().isBlank()) {
            throw new RegraNegocioException("A descrição do relato não pode ficar vazia.");
        }

        if (request.data() != null) reclamacao.setData(request.data());
        if (request.horario() != null) reclamacao.setHorario(request.horario());
        reclamacao.setMidia(request.midia() != null ? request.midia().trim() : null);
        reclamacao.setDescricao(request.descricao().trim());

        return reclamacaoRepository.save(reclamacao);
    }

    @Transactional
    public void excluir(Integer id) {
        Reclamacao reclamacao = reclamacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Relato não encontrado com ID: " + id));
        reclamacaoRepository.delete(reclamacao);
    }

    public List<Reclamacao> listarTodas() {
        return reclamacaoRepository.findAll();
    }

    public List<Reclamacao> listarPorUsuario(Integer usuarioId) {
        return reclamacaoRepository.findByUsuarioId(usuarioId);
    }
}