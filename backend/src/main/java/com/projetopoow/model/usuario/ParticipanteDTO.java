package com.projetopoow.model.usuario;
import java.time.LocalDateTime;

public record ParticipanteDTO(
        Long idUsuario,
        String nome,
        String email,
        LocalDateTime dataInscricao
) {}
