import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ResumenReporte {
  totalProyectos: number;
  pendientes: number;
  enProgreso: number;
  completados: number;
  vencidos: number;
  totalTareas: number;
  tareasPendientes: number;
  tareasCompletadas: number;
  totalOperadores: number;
}

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly apiUrl = 'http://localhost:8081/api/reportes';

  constructor(private http: HttpClient) {}

  resumen(): Observable<ResumenReporte> {
    return this.http.get<ResumenReporte>(`${this.apiUrl}/resumen`);
  }
}
