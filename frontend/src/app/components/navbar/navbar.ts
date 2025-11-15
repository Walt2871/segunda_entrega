import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { Auth } from '../../services/auth'; 
import { CommonModule } from '@angular/common'; 

@Component({
  selector: 'app-navbar',
  standalone: true,
  
  imports: [RouterLink, RouterLinkActive, CommonModule], 
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss'
})
export class Navbar {
  
  
  constructor(private authService: Auth) {}

  isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  isOrganizador(): boolean {
    return this.authService.getRole() === 'ORGANIZADOR';
  }

  isParticipante(): boolean {
    return this.authService.getRole() === 'PARTICIPANTE';
  }

  logout(): void {
    this.authService.logout();
  }
  
}
