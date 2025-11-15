import { Component } from '@angular/core';
import { Auth } from '../../services/auth'; 
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms'; 
import { CommonModule } from '@angular/common'; 
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule], 
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {
  
  loginData = {
    email: '',
    senha: ''
  };

  errorMessage: string | null = null;

  constructor(
    private authService: Auth,
    private router: Router
  ) {}

  onSubmit(): void {
    this.errorMessage = null; 

    this.authService.login(this.loginData).subscribe({
      next: (response) => {
        console.log('Login bem-sucedido');
        this.router.navigate(['/home']);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Erro no login:', err);
        
        if (err.status === 0 || err.status === 503) {
          this.errorMessage = 'Não foi possível conectar ao servidor. Tente novamente mais tarde.';
        } else if (err.status === 401) {
          this.errorMessage = 'E-mail ou senha inválidos. Tente novamente.';
        } else {
          this.errorMessage = 'Ocorreu um erro inesperado.';
        }
      }
    });
  }
}