package com.projetopoow.model.evento;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class EventoMapper {
    private String calcularStatus(Evento evento) {
        if (evento.getStatus() == StatusEvento.CANCELADO) {
            return "CANCELADO";
        }
        LocalDateTime agora = LocalDateTime.now();
        if (evento.getDataFim().isBefore(agora)) {
            return "FINALIZADO";
        }
        if (evento.getDataInicio().isBefore(agora)) {
            return "EM ANDAMENTO";
        }
        if (evento.getStatus() != StatusEvento.ABERTO) {
            return "EM BREVE";
        }
        if (evento.getInscricoes().size() >= evento.getLimiteVagas()) {
            return "LOTADO";
        }
        return "INSCRIÇÕES ABERTAS";
    }

    public EventoResponseDTO paraDTO(Evento evento) {
        return new EventoResponseDTO(
                evento.getIdEvento(),
                evento.getTitulo(),
                evento.getDescricao(),
                evento.getDataInicio(),
                evento.getDataFim(),
                evento.getLimiteVagas(),
                evento.getInscricoes().size(),
                calcularStatus(evento),
                evento.getOrganizador().getNome()
        );
    }
}