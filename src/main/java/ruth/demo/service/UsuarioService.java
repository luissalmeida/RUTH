package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ruth.demo.dto.UsuarioRequest;
import ruth.demo.exception.RecursoNaoEncontradoException;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Usuario;
import ruth.demo.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Usuario cadastrar(UsuarioRequest request) {
        if (request.nome() == null || request.nome().isBlank()) {
            throw new RegraNegocioException("O nome do usuário é obrigatório.");
        }
        String cpfLimpo = request.cpf() != null ? request.cpf().replaceAll("\\D", "") : "";
        if (cpfLimpo.length() != 11) {
            throw new RegraNegocioException("O CPF deve conter exatamente 11 dígitos.");
        }
        if (request.matricula() == null || request.matricula().isBlank()) {
            throw new RegraNegocioException("A matrícula é obrigatória.");
        }
        if (usuarioRepository.findByCpf(cpfLimpo).isPresent()) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este CPF.");
        }
        if (usuarioRepository.findByMatricula(request.matricula().trim()).isPresent()) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com esta matrícula.");
        }

        String beneficioNormalizado = normalizarBeneficio(request.beneficio());

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setCpf(cpfLimpo);
        usuario.setMatricula(request.matricula().trim());
        usuario.setBeneficio(beneficioNormalizado);

        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado com ID: " + id));
    }

    public Usuario buscarPorCpfOuMatricula(String identificador) {
        String limpo = identificador.trim();
        return usuarioRepository.findByCpf(limpo.replaceAll("\\D", ""))
                .or(() -> usuarioRepository.findByMatricula(limpo))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado para o identificador informado."));
    }

    // Regra de Negócio RN-002: Preço adaptado ao perfil de benefício
    public BigDecimal calcularValorTicket(String beneficio) {
        if (beneficio == null) {
            return new BigDecimal("24.00");
        }
        return switch (beneficio.toUpperCase()) {
            case "PRAE" -> new BigDecimal("2.00");
            case "SUBSIDIO_50" -> new BigDecimal("12.00");
            default -> new BigDecimal("24.00"); // EXTERNO
        };
    }

    private String normalizarBeneficio(String beneficio) {
        if (beneficio == null || beneficio.isBlank()) {
            return "EXTERNO";
        }
        String upper = beneficio.trim().toUpperCase();
        if (!upper.equals("EXTERNO") && !upper.equals("SUBSIDIO_50") && !upper.equals("PRAE")) {
            throw new RegraNegocioException("Benefício inválido. Use: EXTERNO, SUBSIDIO_50 ou PRAE.");
        }
        return upper;
    }
}