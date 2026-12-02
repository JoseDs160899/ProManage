import { Injectable } from '@angular/core';
import { API_BASE_URL } from './api-config';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Tarea } from '../models/tarea.model';

@Injectable({ providedIn: 'root' })
export class TareaService {
  private readonly apiUrl = `${API_BASE_URL}/tareas`;

  constructor(private http: HttpClient) {}

  listarPorProyecto(proyectoId: number): Observable<Tarea[]> {
    return this.http.get<Tarea[]>(`${this.apiUrl}/proyecto/${proyectoId}`);
  }

  listarPendientes(proyectoId: number): Observable<Tarea[]> {
    return this.http.get<Tarea[]>(`${this.apiUrl}/proyecto/${proyectoId}/pendientes`);
  }

  listarMias(): Observable<Tarea[]> {
    return this.http.get<Tarea[]>(`${this.apiUrl}/mias`);
  }

  crear(proyectoId: number, titulo: string, operadorId?: number | null): Observable<Tarea> {
    return this.http.post<Tarea>(`${this.apiUrl}/proyecto/${proyectoId}`, {
      titulo,
      operadorId: operadorId ?? null
    });
  }

  asignarOperador(tareaId: number, operadorId: number | null): Observable<Tarea> {
    return this.http.patch<Tarea>(`${this.apiUrl}/${tareaId}/asignar`, { operadorId });
  }

  completar(id: number, valor = true): Observable<Tarea> {
    return this.http.patch<Tarea>(`${this.apiUrl}/${id}/completar?valor=${valor}`, {});
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
