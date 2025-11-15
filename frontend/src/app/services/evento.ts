import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Evento } from '../models/evento.model';
import { CriarEventoRequest } from '../models/criar-evento.request';
import { Participante } from '../models/participante.model';

@Injectable({
  providedIn: 'root'
})
export class EventoService {
  private apiUrl = 'http://localhost:8080/projeto-poow/api/eventos';

  constructor(private http: HttpClient) { }

  public getEventosPublicos(): Observable<Evento[]> {
    return this.http.get<Evento[]>(`${this.apiUrl}/publicos`);
  }

  public getMeusEventos(): Observable<Evento[]> {
    return this.http.get<Evento[]>(`${this.apiUrl}/meus-eventos`);
  }

  public criarEvento(eventoData: CriarEventoRequest): Observable<Evento> {
    return this.http.post<Evento>(this.apiUrl, eventoData);
  }

  public getEventoDetalhe(id: string): Observable<Evento> {
    return this.http.get<Evento>(`${this.apiUrl}/${id}`);
  }

  public getParticipantes(idEvento: string): Observable<Participante[]> {
    return this.http.get<Participante[]>(`${this.apiUrl}/${idEvento}/participantes`);
  }

  public atualizarEvento(id: string, eventoData: CriarEventoRequest): Observable<Evento> {
    return this.http.put<Evento>(`${this.apiUrl}/${id}`, eventoData);
  }
}
