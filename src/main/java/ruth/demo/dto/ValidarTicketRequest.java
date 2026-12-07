package ruth.demo.dto;

public record ValidarTicketRequest(
        String qrCode,
        Integer administradorId
) {}