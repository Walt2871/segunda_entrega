import { Component } from '@angular/core';
import { Auth } from '../../services/auth';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './register.html',
  styleUrl: './register.scss'
})
export class Register {

  registerData = {
    nome: '',
    email: '',
    senha: '',
    tipo: 'PARTICIPANTE' 
  };

  errorMessage: string | null = null;

  constructor(
    private authService: Auth,
    private router: Router
  ) {}

  onSubmit(): void {
    this.errorMessage = null;

    this.authService.registrar(this.registerData).subscribe({
      next: () => {
        alert('Registro realizado com sucesso! Faça o login.');
        this.router.navigate(['/login']);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Erro no registro:', err);
        
        if (err.status === 0 || err.status === 503) {
          this.errorMessage = 'Não foi possível conectar ao servidor. Tente novamente mais tarde.';
        } else if (err.status === 409 || (err.error && err.error.erro === 'E-mail já está em uso.')) {
          this.errorMessage = 'Este e-mail já está cadastrado.';
        } else {
          this.errorMessage = 'Ocorreu um erro inesperado no registro.';
        }
      }
    });
  }
}