package com.projetopoow.model.evento;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CriarEventoRequest(
        @NotBlank String titulo,
        @NotBlank String descricao,
        @NotNull @Future LocalDateTime dataInicio,
        @NotNull @Future LocalDateTime dataFim,
        @NotNull @Min(1) Integer limiteVagas
) {}
