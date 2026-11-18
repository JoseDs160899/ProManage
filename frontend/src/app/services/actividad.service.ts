import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Actividad } from '../models/actividad.model';

@Injectable({ providedIn: 'root' })
export class ActividadService {
  private readonly apiUrl = 'http://localhost:8081/api/actividades';

  constructor(private http: HttpClient) {}

  listarRecientes(): Observable<Actividad[]> {
    return this.http.get<Actividad[]>(this.apiUrl);
  }

  porProyecto(proyectoId: number): Observable<Actividad[]> {
    return this.http.get<Actividad[]>(`${this.apiUrl}/proyecto/${proyectoId}`);
  }
}
