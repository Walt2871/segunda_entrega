package com.projetopoow.model.usuario;


import com.projetopoow.model.evento.Evento;
import com.projetopoow.model.inscricao.Inscricao;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "idUsuario")
@Entity
@Table(name = "Usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @NotBlank(message = "O nome não pode estar em branco.")
    @Size(min = 2, max = 255, message = "O nome deve ter entre 2 e 255 caracteres.")
    @Column(nullable = false, length = 255)
    private String nome;

    @NotBlank(message = "O e-mail não pode estar em branco.")
    @Email(message = "O formato do e-mail é inválido.")
    @Size(max = 255, message = "O e-mail não pode exceder 255 caracteres.")
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank(message = "A senha não pode estar em branco.")
    @Column(nullable = false, length = 255)
    private String senha;

    @NotNull(message = "O tipo de usuário (perfil) não pode ser nulo.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoUsuario tipo;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(
            mappedBy = "organizador",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<Evento> eventosOrganizados = new HashSet<>();

    @OneToMany(
            mappedBy = "usuario",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<Inscricao> inscricoes = new HashSet<>();
}
