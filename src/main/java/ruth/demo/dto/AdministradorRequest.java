package ruth.demo.dto;

public record AdministradorRequest(
        String nome,
        String email,
        String nivelAcesso // ADMIN ou OPERADOR
) {}