package com.projetopoow.service;

import com.projetopoow.exception.RecursoNaoEncontradoException;
import com.projetopoow.exception.RegraDeNegocioException;
import com.projetopoow.model.evento.*;
import com.projetopoow.model.inscricao.Inscricao;
import com.projetopoow.model.inscricao.InscricaoId;
import com.projetopoow.model.inscricao.InscricaoRepository;
import com.projetopoow.model.usuario.TipoUsuario;
import com.projetopoow.model.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final UsuarioService usuarioService;
    private final EventoService eventoService;
    private final EventoMapper eventoMapper;

    @Transactional
    public void criarInscricao(Long idEvento, Long idParticipante) {
        Usuario participante = usuarioService.getUsuarioPorId(idParticipante);
        if (participante.getTipo() != TipoUsuario.PARTICIPANTE) {
            throw new RegraDeNegocioException("Apenas participantes podem se inscrever.");
        }
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        InscricaoId inscricaoId = new InscricaoId(idParticipante, idEvento);
        if (inscricaoRepository.existsById(inscricaoId)) {
            throw new RegraDeNegocioException("Usuário já inscrito neste evento.");
        }
        if (LocalDateTime.now().isAfter(evento.getDataInicio())) {
            throw new RegraDeNegocioException("Inscrições encerradas. O evento já começou.");
        }
        int inscritos = evento.getInscricoes().size();
        if (inscritos >= evento.getLimiteVagas()) {
            throw new RegraDeNegocioException("Evento lotado.");
        }
        if (evento.getStatus() != StatusEvento.ABERTO) {
            throw new RegraDeNegocioException("Este evento não está aberto para inscrições.");
        }
        Inscricao novaInscricao = new Inscricao(participante, evento);
        inscricaoRepository.save(novaInscricao);
    }

    @Transactional
    public void cancelarInscricao(Long idEvento, Long idParticipante) {
        Inscricao inscricao = inscricaoRepository.findById(new InscricaoId(idParticipante, idEvento))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada."));
        LocalDateTime limiteCancelamento = inscricao.getEvento().getDataInicio().minusHours(24);
        if (LocalDateTime.now().isAfter(limiteCancelamento)) {
            throw new RegraDeNegocioException("Não é possível cancelar. O prazo de 24h antes do evento foi atingido.");
        }
        inscricaoRepository.delete(inscricao);
    }
    @Transactional(readOnly = true)
    public List<EventoResponseDTO> listarMinhasInscricoes(Long idParticipante) {
        Usuario participante = usuarioService.getUsuarioPorId(idParticipante);
        return participante.getInscricoes().stream()
                .map(Inscricao::getEvento)
                .map(eventoMapper::paraDTO)
                .collect(Collectors.toList());
    }
}
