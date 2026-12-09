package ruth.demo.dto;

public record LoginRequest(
        String identificador,
        String senha
) {}