import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { EventoService } from '../../services/evento';
import { CriarEventoRequest } from '../../models/criar-evento.request';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-editar-evento',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './editar-evento.html',
  styleUrl: './editar-evento.scss'
})
export class EditarEvento implements OnInit {
  public eventoId: string | null = null;
  public eventoData: CriarEventoRequest = {
    titulo: '',
    descricao: '',
    dataInicio: '',
    dataFim: '',
    limiteVagas: 1
  };
  public isLoading = true; 
  public errorMessage: string | null = null;
  public minStartDate: string = '';
  public formErrorMessage: string | null = null;
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private eventoService: EventoService
  ) {}

  ngOnInit(): void {
    this.setMinStartDate(); 
    this.eventoId = this.route.snapshot.paramMap.get('id');
    
    if (!this.eventoId) {
      this.errorMessage = "ID do evento não encontrado.";
      this.isLoading = false;
      return;
    }

    this.eventoService.getEventoDetalhe(this.eventoId).subscribe({
      next: (evento) => {
        this.eventoData = {
          titulo: evento.titulo,
          descricao: evento.descricao,
          dataInicio: evento.dataInicio.slice(0, 16),
          dataFim: evento.dataFim.slice(0, 16),
          limiteVagas: evento.limiteVagas
        };
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = "Erro ao carregar dados do evento.";
        this.isLoading = false;
      }
    });
  }

  setMinStartDate(): void {
    const now = new Date();
    const year = now.getFullYear();
    const month = (now.getMonth() + 1).toString().padStart(2, '0');
    const day = now.getDate().toString().padStart(2, '0');
    const hours = now.getHours().toString().padStart(2, '0');
    const minutes = now.getMinutes().toString().padStart(2, '0');
    this.minStartDate = `${year}-${month}-${day}T${hours}:${minutes}`;
  }

  onDataInicioChange(): void {
    if (this.eventoData.dataFim && this.eventoData.dataFim < this.eventoData.dataInicio) {
      this.eventoData.dataFim = this.eventoData.dataInicio;
      this.formErrorMessage = 'A data de fim foi ajustada, pois não pode ser anterior à data de início.';
    } else {
      this.formErrorMessage = null;
    }
  }
  
  validateDatas(): boolean {
    if (this.eventoData.dataFim < this.eventoData.dataInicio) {
      this.errorMessage = 'Erro de Validação: A data de fim não pode ser anterior à data de início.';
      return false;
    }
    this.errorMessage = null;
    return true;
  }
 
  onSubmit(): void {
    if (!this.eventoId) return;
    this.errorMessage = null;
    this.formErrorMessage = null;
    if (!this.validateDatas()) {
      return;
    }

    this.isLoading = true;

    this.eventoService.atualizarEvento(this.eventoId, this.eventoData).subscribe({
      next: () => {
        this.isLoading = false;
        alert('Evento atualizado com sucesso!');
        this.router.navigate(['/meus-eventos']);
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        if (err.status === 400 && err.error?.erro) {
          this.errorMessage = `Erro de validação: ${err.error.erro}`;
        } else {
          this.errorMessage = 'Ocorreu um erro ao atualizar o evento.';
        }
      }
    });
  }
}
