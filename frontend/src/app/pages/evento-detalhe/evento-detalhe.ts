import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Evento } from '../../models/evento.model';
import { EventoService } from '../../services/evento';
import { Auth } from '../../services/auth';
import { InscricaoService } from '../../services/inscricao';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-evento-detalhe',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './evento-detalhe.html',
  styleUrl: './evento-detalhe.scss'
})
export class EventoDetalhe implements OnInit {

  public evento: Evento | null = null;
  public isLoading = true;
  public errorMessage: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private eventoService: EventoService,
    public authService: Auth,
    private inscricaoService: InscricaoService
  ) { }

  ngOnInit(): void {
    this.carregarDetalhesEvento();
  }

  carregarDetalhesEvento(): void {
    const eventoId = this.route.snapshot.paramMap.get('id');
    if (!eventoId) {
      this.errorMessage = "ID do evento não encontrado.";
      this.isLoading = false;
      return;
    }
    this.isLoading = true;
    this.eventoService.getEventoDetalhe(eventoId).subscribe({
      next: (dados) => {
        this.evento = dados;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Erro ao carregar detalhes do evento:", err);
        this.errorMessage = "Evento não encontrado ou indisponível.";
        this.isLoading = false;
      }
    });
  }
  
  isParticipante(): boolean {
    return this.authService.isLoggedIn() && this.authService.getRole() === 'PARTICIPANTE';
  }

  podeInscrever(): boolean {
    if (!this.evento || !this.isParticipante()) {
      return false;
    }
    return this.evento.statusCalculado === 'INSCRIÇÕES ABERTAS';
  }

  onInscreverSe(): void {
    if (!this.evento) return;

    this.isLoading = true;
    this.errorMessage = null;

    this.inscricaoService.criarInscricao(this.evento.idEvento).subscribe({
      next: () => {
        this.isLoading = false;
        alert('Inscrição realizada com sucesso!');
        this.router.navigate(['/minhas-inscricoes']);
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        if (err.status === 400 || err.status === 409) {
          this.errorMessage = err.error?.erro || 'Não foi possível se inscrever.';
        } else {
          this.errorMessage = 'Ocorreu um erro. Tente novamente.';
        }
      }
    });
  }
}
