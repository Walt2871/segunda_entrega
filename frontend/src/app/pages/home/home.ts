import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.scss'
})
export class Home {
  constructor(private authService: Auth) {}
  
  get isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  get isOrganizador(): boolean {
    return this.authService.getRole() === 'ORGANIZADOR';
  }

  get isParticipante(): boolean {
    return this.authService.getRole() === 'PARTICIPANTE';
  }
}