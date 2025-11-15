import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EventoService } from '../../services/evento';
import { Evento } from '../../models/evento.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-listar-eventos',
  standalone: true,
  imports: [CommonModule, RouterLink], 
  templateUrl: './listar-eventos.html',
  styleUrl: './listar-eventos.scss'
})
export class ListarEventos implements OnInit {
  public eventos: Evento[] = [];
  public isLoading = true;
  public errorMessage: string | null = null;
  constructor(private eventoService: EventoService) { }

  ngOnInit(): void {
    this.carregarEventos();
  }

  carregarEventos(): void {
    this.isLoading = true;
    this.errorMessage = null;

    this.eventoService.getEventosPublicos().subscribe({
      next: (dados) => {
        this.eventos = dados;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Erro ao carregar eventos:", err);
        this.errorMessage = "Não foi possível carregar os eventos. Tente novamente mais tarde.";
        this.isLoading = false;
      }
    });
  }
}