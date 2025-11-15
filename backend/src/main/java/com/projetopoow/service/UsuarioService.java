package com.projetopoow.service;

import com.projetopoow.exception.RegraDeNegocioException;
import com.projetopoow.model.usuario.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.projetopoow.exception.EmailJaCadastradoException;
import com.projetopoow.exception.RecursoNaoEncontradoException;

@Service
@RequiredArgsConstructor 
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario registrarUsuario(CriarUsuarioRequest request) {
        
        if (usuarioRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailJaCadastradoException("E-mail já está em uso.");
        }
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(request.nome());
        novoUsuario.setEmail(request.email());
        novoUsuario.setSenha(passwordEncoder.encode(request.senha()));
        novoUsuario.setTipo(request.tipo());
        return usuarioRepository.save(novoUsuario);
    }


    @Transactional(readOnly = true)
    public Usuario getUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO getMeuPerfil(Long id) {
        Usuario usuario = getUsuarioPorId(id);
        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo(),
                usuario.getDataCriacao()
        );
    }

    @Transactional
    public UsuarioResponseDTO atualizarPerfil(Long id, AtualizarPerfilRequest request) {
        Usuario usuario = getUsuarioPorId(id);
        usuario.setNome(request.nome());
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(
                usuarioSalvo.getIdUsuario(),
                usuarioSalvo.getNome(),
                usuarioSalvo.getEmail(),
                usuarioSalvo.getTipo(),
                usuarioSalvo.getDataCriacao()
        );
    }

    @Transactional
    public void alterarSenha(Long id, AlterarSenhaRequest request) {
        Usuario usuario = getUsuarioPorId(id);
        if (!passwordEncoder.matches(request.senhaAntiga(), usuario.getSenha())) {
            throw new RegraDeNegocioException("A senha antiga está incorreta.");
        }
        usuario.setSenha(passwordEncoder.encode(request.novaSenha()));
        usuarioRepository.save(usuario);
    }

}
