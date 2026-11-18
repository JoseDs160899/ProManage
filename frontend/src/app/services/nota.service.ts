import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Nota } from '../models/nota.model';

@Injectable({ providedIn: 'root' })
export class NotaService {
  private readonly apiUrl = 'http://localhost:8081/api/notas';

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
