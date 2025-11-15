package com.projetopoow.controller;

import com.projetopoow.infra.security.UsuarioDetalhes;
import com.projetopoow.model.usuario.*;
import com.projetopoow.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/registrar")
    public ResponseEntity<Void> registrarUsuario(@Valid @RequestBody CriarUsuarioRequest request) {
        Usuario novoUsuario = usuarioService.registrarUsuario(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(novoUsuario.getIdUsuario()).toUri();

        return ResponseEntity.created(location).build();
    }

    @GetMapping("/meu-perfil")
    public ResponseEntity<UsuarioResponseDTO> getMeuPerfil(
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {
        Long idUsuario = usuarioLogado.getId();
        UsuarioResponseDTO perfil = usuarioService.getMeuPerfil(idUsuario);
        return ResponseEntity.ok(perfil);
    }

    @PutMapping("/meu-perfil")
    public ResponseEntity<UsuarioResponseDTO> atualizarMeuPerfil(
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado,
            @Valid @RequestBody AtualizarPerfilRequest request
    ) {
        Long idUsuario = usuarioLogado.getId();
        UsuarioResponseDTO perfilAtualizado = usuarioService.atualizarPerfil(idUsuario, request);
        return ResponseEntity.ok(perfilAtualizado);
    }

    @PatchMapping("/meu-perfil/senha")
    public ResponseEntity<Void> alterarMinhaSenha(
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado,
            @Valid @RequestBody AlterarSenhaRequest request
    ) {
        Long idUsuario = usuarioLogado.getId();
        usuarioService.alterarSenha(idUsuario, request);
        return ResponseEntity.noContent().build();
    }
}
