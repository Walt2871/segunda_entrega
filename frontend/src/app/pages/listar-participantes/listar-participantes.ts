import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { EventoService } from '../../services/evento';
import { Evento } from '../../models/evento.model';
import { Participante } from '../../models/participante.model';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-listar-participantes',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './listar-participantes.html',
  styleUrl: './listar-participantes.scss'
})
export class ListarParticipantes implements OnInit {

  public evento: Evento | null = null;
  public participantes: Participante[] = [];
  public isLoading = true;
  public errorMessage: string | null = null;
  private eventoId: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private eventoService: EventoService
  ) {}

  ngOnInit(): void {
    this.eventoId = this.route.snapshot.paramMap.get('id');
    
    if (!this.eventoId) {
      this.errorMessage = "ID do evento não fornecido.";
      this.isLoading = false;
      return;
    }
    
    this.carregarDados();
  }

  carregarDados(): void {
    if (!this.eventoId) return;

    this.isLoading = true;
    this.errorMessage = null;
    forkJoin({
      evento: this.eventoService.getEventoDetalhe(this.eventoId),
      participantes: this.eventoService.getParticipantes(this.eventoId)
    }).subscribe({
      next: (resultado) => {
        this.evento = resultado.evento;
        this.participantes = resultado.participantes;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Erro ao carregar dados:", err);
        this.errorMessage = "Não foi possível carregar os dados. Verifique suas permissões.";
        this.isLoading = false;
      }
    });
  }
}