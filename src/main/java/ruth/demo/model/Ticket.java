package ruth.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToOne
    @JoinColumn(name = "pagamento_id", nullable = false, unique = true)
    private Pagamento pagamento;

    @Column(nullable = false, length = 50)
    private String refeicao;

    @Column(name = "qr_code", nullable = false, unique = true, length = 255)
    private String qrCode;

    @Column(nullable = false, length = 30)
    private String status; // ATIVO, VALIDADO, EXPIRADO

    @Column(nullable = false)
    private LocalDateTime validade;

    @ManyToOne
    @JoinColumn(name = "administrador_id")
    private Administrador administrador;

    @Column(name = "data_validacao")
    private LocalDateTime dataValidacao;
}