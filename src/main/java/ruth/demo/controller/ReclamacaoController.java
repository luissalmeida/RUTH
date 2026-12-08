package ruth.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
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

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Integer id, @RequestBody ReclamacaoRequest request) {
        return ResponseEntity.ok(reclamacaoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Integer id) {
        reclamacaoService.excluir(id);
        return ResponseEntity.ok(Map.of("mensagem", "Relato excluído com sucesso."));
    }
}