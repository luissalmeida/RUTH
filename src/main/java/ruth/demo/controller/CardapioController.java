package ruth.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ruth.demo.dto.CardapioRequest;
import ruth.demo.service.CardapioService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/cardapios")
@RequiredArgsConstructor
public class CardapioController {

    private final CardapioService cardapioService;

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody CardapioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardapioService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        if (data != null) {
            return ResponseEntity.ok(cardapioService.listarPorData(data));
        }
        return ResponseEntity.ok(cardapioService.listarTodos());
    }

    @GetMapping("/hoje")
    public ResponseEntity<?> cardapioDeHoje() {
        return ResponseEntity.ok(cardapioService.listarPorData(LocalDate.now()));
    }
}