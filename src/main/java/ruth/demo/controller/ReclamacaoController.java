package ruth.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ruth.demo.dto.ReclamacaoRequest;
import ruth.demo.service.ReclamacaoService;

@RestController
@RequestMapping("/api/v1/reclamacoes")
@RequiredArgsConstructor
public class ReclamacaoController {

    private final ReclamacaoService reclamacaoService;

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody ReclamacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reclamacaoService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<?> listarTodas() {
        return ResponseEntity.ok(reclamacaoService.listarTodas());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Integer usuarioId) {
        return ResponseEntity.ok(reclamacaoService.listarPorUsuario(usuarioId));
    }
}