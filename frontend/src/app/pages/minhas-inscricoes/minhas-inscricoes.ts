import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Evento } from '../../models/evento.model';
import { InscricaoService } from '../../services/inscricao';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-minhas-inscricoes',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './minhas-inscricoes.html',
  styleUrl: './minhas-inscricoes.scss'
})
export class MinhasInscricoes implements OnInit {

  public eventosInscritos: Evento[] = [];
  public isLoading = true;
  public errorMessage: string | null = null;
  public successMessage: string | null = null;

  constructor(private inscricaoService: InscricaoService) { }

  ngOnInit(): void {
    this.carregarMinhasInscricoes();
  }

  limparMensagens(): void {
    this.errorMessage = null;
    this.successMessage = null;
  }

  carregarMinhasInscricoes(): void {
    this.isLoading = true;
    this.limparMensagens;

    this.inscricaoService.getMinhasInscricoes().subscribe({
      next: (dados) => {
        this.eventosInscritos = dados;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Erro ao carregar inscrições:", err);
        this.errorMessage = "Não foi possível carregar suas inscrições.";
        this.isLoading = false;
      }
    });
  }

  cancelarInscricao(idEvento: number): void {
    this.isLoading = true;
    this.limparMensagens;
    if (!confirm('Você tem certeza que deseja cancelar esta inscrição?')) {
      this.isLoading = false;
      return;
    }

    this.inscricaoService.cancelarInscricao(idEvento).subscribe({
      next: () => {
        this.isLoading = false;
        this.successMessage = "Inscrição cancelada com sucesso!";
        this.eventosInscritos = this.eventosInscritos.filter(
          evento => evento.idEvento !== idEvento
        );
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        if (err.status === 400 && err.error?.erro) {
          this.errorMessage = err.error.erro;
        } else {
          this.errorMessage = "Não foi possível cancelar a inscrição.";
        }
        console.error("Erro ao cancelar:", err);
      }
    });
  }
}