package ruth.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ruth.demo.dto.CardapioRequest;
import ruth.demo.exception.RegraNegocioException;
import ruth.demo.model.Administrador;
import ruth.demo.model.Cardapio;
import ruth.demo.repository.CardapioRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardapioService {

    private final CardapioRepository cardapioRepository;
    private final AdministradorService administradorService;

    public Cardapio cadastrar(CardapioRequest request) {
        if (request.administradorId() == null) {
            throw new RegraNegocioException("O ID do administrador responsável é obrigatório.");
        }
        if (request.imagem() == null || request.imagem().isBlank()) {
            throw new RegraNegocioException("O caminho ou URL da imagem do cardápio é obrigatório.");
        }

        Administrador admin = administradorService.buscarPorId(request.administradorId());
        if (!Boolean.TRUE.equals(admin.getStatus())) {
            throw new RegraNegocioException("Administrador inativo não pode cadastrar cardápio.");
        }

        LocalDate dataCardapio = request.data() != null ? request.data() : LocalDate.now();
        LocalTime horarioCardapio = request.horario() != null ? request.horario() : LocalTime.of(11, 0);

        Cardapio cardapio = new Cardapio();
        cardapio.setData(dataCardapio);
        cardapio.setHorario(horarioCardapio);
        cardapio.setImagem(request.imagem().trim());
        cardapio.setAdministrador(admin);

        return cardapioRepository.save(cardapio);
    }

    public List<Cardapio> listarTodos() {
        return cardapioRepository.findAll();
    }

    public List<Cardapio> listarPorData(LocalDate data) {
        LocalDate dataConsulta = (data != null) ? data : LocalDate.now();
        return cardapioRepository.findByDataOrderByHorarioAsc(dataConsulta);
    }
}