package com.projetopoow.model.inscricao;


import com.projetopoow.model.evento.Evento;
import com.projetopoow.model.usuario.Usuario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "Inscricao")
public class Inscricao {

    @EmbeddedId
    @Valid 
    private InscricaoId id;

    @NotNull(message = "A inscrição deve estar associada a um usuário.")
    @Valid 
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @NotNull(message = "A inscrição deve estar associada a um evento.")
    @Valid 
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEvento")
    @JoinColumn(name = "id_evento")
    private Evento evento;

    @CreationTimestamp
    @Column(name = "data_inscricao", nullable = false, updatable = false)
    private LocalDateTime dataInscricao;
    
    public Inscricao(Usuario usuario, Evento evento) {
        this.usuario = usuario;
        this.evento = evento;
        this.id = new InscricaoId(usuario.getIdUsuario(), evento.getIdEvento());
    }
}
