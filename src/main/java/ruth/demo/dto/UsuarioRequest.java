package ruth.demo.dto;

public record UsuarioRequest(
        String nome,
        String cpf,
        String matricula,
        String beneficio, // EXTERNO, SUBSIDIO_50, PRAE
        String senha
) {}