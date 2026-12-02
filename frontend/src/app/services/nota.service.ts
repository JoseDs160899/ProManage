import { Injectable } from '@angular/core';
import { API_BASE_URL } from './api-config';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Nota } from '../models/nota.model';

@Injectable({ providedIn: 'root' })
export class NotaService {
  private readonly apiUrl = `${API_BASE_URL}/notas`;

  constructor(private http: HttpClient) {}

  listarPorProyecto(proyectoId: number): Observable<Nota[]> {
    return this.http.get<Nota[]>(`${this.apiUrl}/proyecto/${proyectoId}`);
  }

  crear(proyectoId: number, contenido: string): Observable<Nota> {
    return this.http.post<Nota>(`${this.apiUrl}/proyecto/${proyectoId}`, { contenido });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
