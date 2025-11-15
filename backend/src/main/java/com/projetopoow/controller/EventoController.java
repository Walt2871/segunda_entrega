package com.projetopoow.controller;

import com.projetopoow.infra.security.UsuarioDetalhes;
import com.projetopoow.model.evento.CriarEventoRequest;
import com.projetopoow.model.evento.EditarVagasRequest;
import com.projetopoow.model.evento.EventoResponseDTO;
import com.projetopoow.model.usuario.ParticipanteDTO;
import com.projetopoow.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService eventoService;

    @PostMapping
    public ResponseEntity<EventoResponseDTO> criarEvento(
            @Valid @RequestBody CriarEventoRequest request,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {

        Long idOrganizador = usuarioLogado.getId();

        EventoResponseDTO eventoCriado = eventoService.criarEvento(request, idOrganizador);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(eventoCriado.idEvento()).toUri();

        return ResponseEntity.created(location).body(eventoCriado);
    }

    @GetMapping("/publicos")
    public ResponseEntity<List<EventoResponseDTO>> listarEventosPublicos() {
        List<EventoResponseDTO> eventos = eventoService.listarEventosPublicos();
        return ResponseEntity.ok(eventos);
    }

    @PatchMapping("/{idEvento}/vagas")
    public ResponseEntity<EventoResponseDTO> editarVagas(
            @PathVariable Long idEvento,
            @Valid @RequestBody EditarVagasRequest request,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {
        Long idOrganizador = usuarioLogado.getId();

        EventoResponseDTO eventoAtualizado = eventoService.editarVagas(idEvento, request.novasVagas(), idOrganizador);
        return ResponseEntity.ok(eventoAtualizado);
    }

    @PostMapping("/{idEvento}/cancelar")
    public ResponseEntity<Void> cancelarEvento(
            @PathVariable Long idEvento,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {
        Long idOrganizador = usuarioLogado.getId();

        eventoService.cancelarEvento(idEvento, idOrganizador);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{idEvento}/participantes")
    public ResponseEntity<List<ParticipanteDTO>> listarParticipantes(
            @PathVariable Long idEvento,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {
        Long idOrganizador = usuarioLogado.getId();

        List<ParticipanteDTO> participantes = eventoService.listarParticipantes(idEvento, idOrganizador);
        return ResponseEntity.ok(participantes);
    }

    @GetMapping("/meus-eventos")
    public ResponseEntity<List<EventoResponseDTO>> getMeusEventos(
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {
        List<EventoResponseDTO> eventos = eventoService.getEventosPorOrganizador(usuarioLogado.getId());
        return ResponseEntity.ok(eventos);
    }

    @GetMapping("/{idEvento}")
    public ResponseEntity<EventoResponseDTO> getDetalhesEventoPorId(@PathVariable Long idEvento) {
        EventoResponseDTO evento = eventoService.getDetalhesEvento(idEvento);
        return ResponseEntity.ok(evento);
    }

    @PutMapping("/{idEvento}")
    public ResponseEntity<EventoResponseDTO> atualizarEvento(
            @PathVariable Long idEvento,
            @Valid @RequestBody CriarEventoRequest request,
            @AuthenticationPrincipal UsuarioDetalhes usuarioLogado
    ) {
        EventoResponseDTO eventoAtualizado = eventoService.atualizarEvento(
                idEvento,
                request,
                usuarioLogado.getId()
        );
        return ResponseEntity.ok(eventoAtualizado);
    }
}