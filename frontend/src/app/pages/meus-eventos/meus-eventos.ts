import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Evento } from '../../models/evento.model';
import { EventoService } from '../../services/evento';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-meus-eventos',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './meus-eventos.html',
  styleUrl: './meus-eventos.scss'
})
export class MeusEventos implements OnInit {

  public eventos: Evento[] = [];
  public isLoading = true;
  public errorMessage: string | null = null;

  constructor(private eventoService: EventoService) { }

  ngOnInit(): void {
    this.carregarMeusEventos();
  }

  carregarMeusEventos(): void {
    this.isLoading = true;
    this.errorMessage = null;

    this.eventoService.getMeusEventos().subscribe({
      next: (dados) => {
        this.eventos = dados;
        this.isLoading = false;
      },
      error: (err) => {
        if (err.status === 401 || err.status === 403) {
          this.errorMessage = "Você não tem permissão para ver esta página.";
        } else {
          this.errorMessage = "Não foi possível carregar seus eventos.";
        }
        console.error("Erro ao carregar 'meus eventos':", err);
        this.isLoading = false;
      }
    });
  }
}
