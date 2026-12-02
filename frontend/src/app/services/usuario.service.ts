import { Injectable } from '@angular/core';
import { API_BASE_URL } from './api-config';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Usuario } from '../models/usuario.model';

export interface UsuarioRequest {
  username: string;
  password: string;
  rol: string;
}

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly apiUrl = `${API_BASE_URL}/usuarios`;

  constructor(private http: HttpClient) {}

  listarOperadores(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.apiUrl}/operadores`);
  }

  listarTodos(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.apiUrl);
  }

  crear(payload: UsuarioRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.apiUrl, payload);
  }
}
