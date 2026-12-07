package ruth.demo.dto;

public record ConfirmarPagamentoRequest(
        String refeicao, // ALMOCO, JANTAR
        Boolean aprovado // true = pago, false = recusado
) {}