import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Usuario } from '../models/usuario.model';
import { AtualizarPerfilRequest } from '../models/atualizar-perfil.request';
import { AlterarSenhaRequest } from '../models/alterar-senha.request';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private apiUrl = 'http://localhost:8080/projeto-poow/api/usuarios';

  constructor(private http: HttpClient) { }

  public getMeuPerfil(): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.apiUrl}/meu-perfil`);
  }

  public atualizarPerfil(request: AtualizarPerfilRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.apiUrl}/meu-perfil`, request);
  }

  public alterarSenha(request: AlterarSenhaRequest): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/meu-perfil/senha`, request);
  }
}