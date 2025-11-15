package com.projetopoow.model.evento;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EditarVagasRequest(
        @NotNull
        @Min(value = 1, message = "O número de vagas deve ser maior que zero.") 
        Integer novasVagas
) {}
