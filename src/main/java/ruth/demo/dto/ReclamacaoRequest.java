package ruth.demo.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReclamacaoRequest(
        Integer usuarioId,
        LocalDate data,
        LocalTime horario,
        String midia,
        String descricao
) {}