package ruth.demo.dto;

public record IniciarPagamentoRequest(
        Integer usuarioId,
        String metodo,   // PIX, CREDITO, DEBITO
        String refeicao  // ALMOCO, JANTAR
) {}