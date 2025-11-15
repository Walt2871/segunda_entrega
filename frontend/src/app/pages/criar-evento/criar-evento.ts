import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { EventoService } from '../../services/evento';
import { CriarEventoRequest } from '../../models/criar-evento.request';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-criar-evento',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './criar-evento.html',
  styleUrl: './criar-evento.scss'
})
export class CriarEvento implements OnInit{

  public eventoData: CriarEventoRequest = {
    titulo: '',
    descricao: '',
    dataInicio: '',
    dataFim: '',
    limiteVagas: 50
  };

  public minStartDate: string = '';
  public formErrorMessage: string | null = null;

  public isLoading = false;
  public errorMessage: string | null = null;

  constructor(
    private eventoService: EventoService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.setMinStartDate();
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
    this.isLoading = true;
    this.errorMessage = null;
    console.log("Enviando dados do evento:", this.eventoData);

    this.eventoService.criarEvento(this.eventoData).subscribe({
      next: (eventoCriado) => {
        this.isLoading = false;
        console.log("Evento criado com sucesso:", eventoCriado);
        alert('Evento criado com sucesso!');
        this.router.navigate(['/meus-eventos']);
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        console.error("Erro ao criar evento:", err);
        if (err.status === 400 && err.error?.erro) {
          this.errorMessage = `Erro de validação: ${err.error.erro}`;
        } else {
          this.errorMessage = 'Ocorreu um erro ao criar o evento. Tente novamente.';
        }
      }
    });
  }
}