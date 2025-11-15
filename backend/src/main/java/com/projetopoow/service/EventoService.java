package com.projetopoow.service;

import com.projetopoow.exception.RecursoNaoEncontradoException;
import com.projetopoow.exception.RegraDeNegocioException;
import com.projetopoow.model.evento.*;
import com.projetopoow.model.usuario.ParticipanteDTO;
import com.projetopoow.model.usuario.TipoUsuario;
import com.projetopoow.model.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository eventoRepository;
    private final UsuarioService usuarioService; 
    private final EventoMapper eventoMapper;

    @Transactional
    public EventoResponseDTO criarEvento(CriarEventoRequest request, Long idOrganizador) {
        Usuario organizador = usuarioService.getUsuarioPorId(idOrganizador);
        if (organizador.getTipo() != TipoUsuario.ORGANIZADOR) {
            throw new RegraDeNegocioException("Apenas organizadores podem criar eventos.");
        }
        
        if (!request.dataInicio().isBefore(request.dataFim())) {
            throw new RegraDeNegocioException("Data de início deve ser anterior à data de fim.");
        }
        Evento evento = new Evento();
        evento.setTitulo(request.titulo());
        evento.setDescricao(request.descricao());
        evento.setDataInicio(request.dataInicio());
        evento.setDataFim(request.dataFim());
        evento.setLimiteVagas(request.limiteVagas());
        evento.setOrganizador(organizador);
        evento.setStatus(StatusEvento.ABERTO);
        Evento eventoSalvo = eventoRepository.save(evento);
        return eventoMapper.paraDTO(eventoSalvo);
    }

    @Transactional
    public EventoResponseDTO atualizarEvento(Long idEvento, CriarEventoRequest request, Long idOrganizador) {
        Usuario organizador = usuarioService.getUsuarioPorId(idOrganizador);
        Evento evento = eventoRepository.findById(idEvento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
        if (!evento.getOrganizador().getIdUsuario().equals(organizador.getIdUsuario())) {
            throw new RegraDeNegocioException("Usuário não tem permissão para editar este evento.");
        }
        if (!request.dataInicio().isBefore(request.dataFim())) {
            throw new RegraDeNegocioException("A data de início deve ser anterior à data de fim.");
        }
        int inscritos = evento.getInscricoes().size();
        if (request.limiteVagas() < inscritos) {
            throw new RegraDeNegocioException("O número de vagas não pode ser menor que o número de inscritos (" + inscritos + ").");
        }
        evento.setTitulo(request.titulo());
        evento.setDescricao(request.descricao());
        evento.setDataInicio(request.dataInicio());
        evento.setDataFim(request.dataFim());
        evento.setLimiteVagas(request.limiteVagas());
        Evento eventoSalvo = eventoRepository.save(evento);
        return eventoMapper.paraDTO(eventoSalvo);
    }

    @Transactional
    public EventoResponseDTO editarVagas(Long idEvento, Integer novasVagas, Long idOrganizador) {
        Evento evento = buscarEventoPorId(idEvento);
        validarPropriedade(evento, idOrganizador);
        int inscritos = evento.getInscricoes().size();
        if (novasVagas < inscritos) {
            throw new RegraDeNegocioException("Número de vagas não pode ser menor que o de inscritos (" + inscritos + ").");
        }
        if (novasVagas <= 0) {
            throw new RegraDeNegocioException("Número de vagas deve ser maior que zero.");
        }
        evento.setLimiteVagas(novasVagas);
        Evento eventoSalvo = eventoRepository.save(evento);
        return eventoMapper.paraDTO(eventoSalvo);
    }

    @Transactional
    public void cancelarEvento(Long idEvento, Long idOrganizador) {
        Evento evento = buscarEventoPorId(idEvento);
        validarPropriedade(evento, idOrganizador);
        evento.setStatus(StatusEvento.CANCELADO);
        eventoRepository.save(evento);
    }

    @Transactional(readOnly = true)
    public List<ParticipanteDTO> listarParticipantes(Long idEvento, Long idOrganizador) {
        Evento evento = buscarEventoPorId(idEvento);
        validarPropriedade(evento, idOrganizador);
        return evento.getInscricoes().stream()
                .map(inscricao -> new ParticipanteDTO(
                        inscricao.getUsuario().getIdUsuario(),
                        inscricao.getUsuario().getNome(),
                        inscricao.getUsuario().getEmail(),
                        inscricao.getDataInscricao()
                ))
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<EventoResponseDTO> listarEventosPublicos() {
        return eventoRepository.findAll().stream()
                .map(eventoMapper::paraDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EventoResponseDTO> getEventosPorOrganizador(Long idOrganizador) {
        Usuario organizador = usuarioService.getUsuarioPorId(idOrganizador);
        return organizador.getEventosOrganizados().stream()
                .map(eventoMapper::paraDTO)
                .collect(Collectors.toList());
    }

    public Evento buscarEventoPorId(Long idEvento) {
        return eventoRepository.findById(idEvento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
    }

    private void validarPropriedade(Evento evento, Long idOrganizador) {
        if (!evento.getOrganizador().getIdUsuario().equals(idOrganizador)) {
            throw new RegraDeNegocioException("Usuário não é o organizador deste evento.");
        }
    }

    @Transactional(readOnly = true)
    public EventoResponseDTO getDetalhesEvento(Long idEvento) {
        Evento evento = eventoRepository.findById(idEvento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));

        return eventoMapper.paraDTO(evento);
    }
}
