package ruth.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ruth.demo.dto.ConfirmarPagamentoRequest;
import ruth.demo.dto.IniciarPagamentoRequest;
import ruth.demo.model.Pagamento;
import ruth.demo.model.TentativaPagamento;
import ruth.demo.service.PagamentoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping
    public ResponseEntity<?> iniciar(@RequestBody IniciarPagamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.iniciarPagamento(request));
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<?> confirmar(
            @PathVariable Integer id,
            @RequestBody(required = false) ConfirmarPagamentoRequest request) {
        return ResponseEntity.ok(pagamentoService.confirmarPagamento(id, request));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Pagamento>> listarPorUsuario(@PathVariable Integer usuarioId) {
        return ResponseEntity.ok(pagamentoService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/{id}/tentativas")
    public ResponseEntity<List<TentativaPagamento>> listarTentativas(@PathVariable Integer id) {
        return ResponseEntity.ok(pagamentoService.listarTentativas(id));
    }
}
