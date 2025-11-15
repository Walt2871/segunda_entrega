package com.projetopoow.model.evento;


import com.projetopoow.model.inscricao.Inscricao;
import com.projetopoow.model.usuario.Usuario;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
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
@EqualsAndHashCode(of = "idEvento")
@Entity
@Table(name = "Evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long idEvento;

    @NotBlank(message = "O título não pode estar em branco.")
    @Size(min = 5, max = 255, message = "O título deve ter entre 5 e 255 caracteres.")
    @Column(nullable = false, length = 255)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao; 

    @NotNull(message = "A data de início não pode ser nula.")

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    @NotNull(message = "A data de fim não pode ser nula.")
    @Column(name = "data_fim", nullable = false)
    private LocalDateTime dataFim;

    @NotNull(message = "O limite de vagas não pode ser nulo.")
    @Min(value = 1, message = "O limite de vagas deve ser no mínimo 1.") 
    @Column(name = "limite_vagas", nullable = false)
    private Integer limiteVagas;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @NotNull(message = "O status do evento não pode ser nulo.")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusEvento status = StatusEvento.PLANEJADO;

    @NotNull(message = "O organizador não pode ser nulo.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_organizador", nullable = false)
    private Usuario organizador;

    @OneToMany(
            mappedBy = "evento",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<Inscricao> inscricoes = new HashSet<>();
}
