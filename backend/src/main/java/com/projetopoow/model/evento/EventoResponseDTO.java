package com.projetopoow.model.evento;

import java.time.LocalDateTime;

public record EventoResponseDTO(
        Long idEvento,
        String titulo,
        String descricao,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        int limiteVagas,
        int vagasPreenchidas,
        String statusCalculado,
        String organizadorNome
) {}
