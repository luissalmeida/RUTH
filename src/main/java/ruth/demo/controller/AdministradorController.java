package ruth.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ruth.demo.dto.AdministradorRequest;
import ruth.demo.service.AdministradorService;

@RestController
@RequestMapping("/api/v1/administradores")
@RequiredArgsConstructor
public class AdministradorController {

    private final AdministradorService administradorService;

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody AdministradorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(administradorService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<?> listarTodos() {
        return ResponseEntity.ok(administradorService.listarTodos());
    }

    @GetMapping("/login")
    public ResponseEntity<?> loginPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(administradorService.buscarPorEmail(email));
    }
}