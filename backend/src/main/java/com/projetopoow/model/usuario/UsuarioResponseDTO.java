package com.projetopoow.model.usuario;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long idUsuario,
        String nome,
        String email,
        TipoUsuario tipo,
        LocalDateTime dataCriacao
) {}
