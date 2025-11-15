import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Evento } from '../models/evento.model';

@Injectable({
  providedIn: 'root'
})
export class InscricaoService {

  private apiUrl = 'http://localhost:8080/projeto-poow/api';

  constructor(private http: HttpClient) { }

  public criarInscricao(idEvento: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/eventos/${idEvento}/inscrever`, {});
  }

  public cancelarInscricao(idEvento: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/eventos/${idEvento}/cancelar-inscricao`);
  }

  public getMinhasInscricoes(): Observable<Evento[]> {
    return this.http.get<Evento[]>(`${this.apiUrl}/minhas-inscricoes`);
  }
}