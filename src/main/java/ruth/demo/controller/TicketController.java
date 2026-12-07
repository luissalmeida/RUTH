package ruth.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ruth.demo.dto.ValidarTicketRequest;
import ruth.demo.model.Ticket;
import ruth.demo.service.TicketService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Ticket>> listarPorUsuario(@PathVariable Integer usuarioId) {
        return ResponseEntity.ok(ticketService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/qr/{qrCode}")
    public ResponseEntity<Ticket> buscarPorQrCode(@PathVariable String qrCode) {
        return ResponseEntity.ok(ticketService.buscarPorQrCode(qrCode));
    }

    @PostMapping("/validar")
    public ResponseEntity<Ticket> validar(@RequestBody ValidarTicketRequest request) {
        Ticket ticketValidado = ticketService.validarTicket(request.qrCode(), request.administradorId());
        return ResponseEntity.ok(ticketValidado);
    }
}