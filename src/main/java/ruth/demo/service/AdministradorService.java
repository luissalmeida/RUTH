package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ruth.demo.dto.AdministradorRequest;
import ruth.demo.exception.RecursoNaoEncontradoException;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Administrador;
import ruth.demo.repository.AdministradorRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdministradorService {

    private final AdministradorRepository administradorRepository;

    public Administrador cadastrar(AdministradorRequest request) {
        if (request.nome() == null || request.nome().isBlank()) {
            throw new RegraNegocioException("O nome do administrador é obrigatório.");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new RegraNegocioException("O e-mail do administrador é obrigatório.");
        }
        String emailLimpo = request.email().trim().toLowerCase();
        if (administradorRepository.findByEmail(emailLimpo).isPresent()) {
            throw new RegraNegocioException("Já existe um administrador cadastrado com este e-mail.");
        }

        String nivel = (request.nivelAcesso() == null || request.nivelAcesso().isBlank())
                ? "OPERADOR" : request.nivelAcesso().trim().toUpperCase();
        if (!nivel.equals("ADMIN") && !nivel.equals("OPERADOR")) {
            throw new RegraNegocioException("Nível de acesso inválido. Use ADMIN ou OPERADOR.");
        }

        Administrador admin = new Administrador();
        admin.setNome(request.nome().trim());
        admin.setEmail(emailLimpo);
        admin.setNivelAcesso(nivel);
        admin.setStatus(true);

        return administradorRepository.save(admin);
    }

    public List<Administrador> listarTodos() {
        return administradorRepository.findAll();
    }

    public Administrador buscarPorId(Integer id) {
        return administradorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Administrador não encontrado com ID: " + id));
    }

    public Administrador buscarPorEmail(String email) {
        return administradorRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Administrador não encontrado para o e-mail informado."));
    }
}