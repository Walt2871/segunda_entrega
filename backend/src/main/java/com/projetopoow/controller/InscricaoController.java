package com.projetopoow.controller;

import com.projetopoow.infra.security.UsuarioDetalhes;
import com.projetopoow.model.evento.EventoResponseDTO;
import com.projetopoow.service.InscricaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InscricaoController {

    private final InscricaoService inscricaoService;
    
    @PostMapping("/eventos/{idEvento}/inscrever")
    public ResponseEntity<Void> inscreverEmEvento(
            @PathVariable Long idEvento,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado 
    ) {
        Long idParticipante = usuarioLogado.getId();
        inscricaoService.criarInscricao(idEvento, idParticipante);
        URI location = URI.create(String.format("/api/minhas-inscricoes"));
        return ResponseEntity.created(location).build();
    }

    @DeleteMapping("/eventos/{idEvento}/cancelar-inscricao")
    public ResponseEntity<Void> cancelarInscricao(
            @PathVariable Long idEvento,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado 
    ) {
        Long idParticipante = usuarioLogado.getId();
        inscricaoService.cancelarInscricao(idEvento, idParticipante);
        return ResponseEntity.noContent().build(); 
    }

    @GetMapping("/minhas-inscricoes")
    public ResponseEntity<List<EventoResponseDTO>> listarMinhasInscricoes(
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado 
    ) {
        Long idParticipante = usuarioLogado.getId();
        List<EventoResponseDTO> meusEventos = inscricaoService.listarMinhasInscricoes(idParticipante);
        return ResponseEntity.ok(meusEventos);
    }
}
