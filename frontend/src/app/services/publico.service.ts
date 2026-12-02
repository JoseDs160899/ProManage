import { Injectable } from '@angular/core';
import { API_BASE_URL } from './api-config';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class PublicoService {
  private readonly apiUrl = `${API_BASE_URL}/publico`;

  constructor(private http: HttpClient) {}

  saludo(): Observable<Record<string, unknown>> {
    return this.http.get<Record<string, unknown>>(`${this.apiUrl}/saludo`);
  }

  estado(): Observable<Record<string, unknown>> {
    return this.http.get<Record<string, unknown>>(`${this.apiUrl}/estado`);
  }
}
