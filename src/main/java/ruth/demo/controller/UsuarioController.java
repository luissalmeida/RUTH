package ruth.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ruth.demo.dto.UsuarioRequest;
import ruth.demo.model.Usuario;
import ruth.demo.service.UsuarioService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<Usuario> cadastrar(@RequestBody UsuarioRequest request) {
        Usuario novoUsuario = usuarioService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoUsuario);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @GetMapping("/login")
    public ResponseEntity<?> loginPorIdentificador(@RequestParam String identificador) {
        Usuario usuario = usuarioService.buscarPorCpfOuMatricula(identificador);
        BigDecimal valorRefeicao = usuarioService.calcularValorTicket(usuario.getBeneficio());
        return ResponseEntity.ok(Map.of(
                "usuario", usuario,
                "valorRefeicao", valorRefeicao
        ));
    }
}
