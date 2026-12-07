package ruth.demo.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record CardapioRequest(
        LocalDate data,
        LocalTime horario,
        String imagem,
        Integer administradorId
) {}