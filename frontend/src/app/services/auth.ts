import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';

interface LoginResponse {
  token: string;
}

interface JwtPayload {
  sub: string;
  scope: string;
  iat: number;
  exp: number;
}

@Injectable({
  providedIn: 'root'
})
export class Auth {
  private apiUrl = 'http://localhost:8080/projeto-poow/api';

  constructor(
    private http: HttpClient,
    private router: Router
  ) { }

  registrar(dadosUsuario: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/usuarios/registrar`, dadosUsuario);
  }

  login(credenciais: any): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/login`, credenciais).pipe(
      tap(response => {
        this.salvarToken(response.token);
      })
    );
  }

  private salvarToken(token: string): void {
    localStorage.setItem('jwt_token', token);
  }

  logout(): void {
    localStorage.removeItem('jwt_token');
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('jwt_token');
  }

  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) {
      return false;
    }
    
    const decoded = this.getDecodedToken();
    return decoded ? decoded.exp > (Date.now() / 1000) : false;
  }

  private getDecodedToken(): JwtPayload | null {
    const token = this.getToken();
    if (token) {
      try {
        return jwtDecode<JwtPayload>(token);
      } catch (error) {
        console.error("Erro ao decodificar token:", error);
        return null;
      }
    }
    return null;
  }

  getRole(): 'ORGANIZADOR' | 'PARTICIPANTE' | null {
    const decoded = this.getDecodedToken();
    return decoded ? (decoded.scope as any) : null;
  }
}
