package ruth.demo.dto;

public record AvaliacaoRequest(
        Integer usuarioId,
        String refeicao, // ALMOCO ou JANTAR
        Integer nota,    // 1 a 5
        String comentario
) {}