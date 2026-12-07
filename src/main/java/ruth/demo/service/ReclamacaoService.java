package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ruth.demo.dto.ReclamacaoRequest;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Reclamacao;
import ruth.demo.model.Usuario;
import ruth.demo.repository.ReclamacaoRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReclamacaoService {

    private final ReclamacaoRepository reclamacaoRepository;
    private final UsuarioService usuarioService;

    public Reclamacao registrar(ReclamacaoRequest request) {
        if (request.usuarioId() == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório para registrar uma reclamação.");
        }
        if (request.descricao() == null || request.descricao().isBlank()) {
            throw new RegraNegocioException("A descrição da reclamação é obrigatória (RU-003).");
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

    public List<Reclamacao> listarTodas() {
        return reclamacaoRepository.findAll();
    }

    public List<Reclamacao> listarPorUsuario(Integer usuarioId) {
        return reclamacaoRepository.findByUsuarioId(usuarioId);
    }
}