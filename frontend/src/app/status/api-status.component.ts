import { API_BASE_URL } from '../services/api-config';
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PublicoService } from '../services/publico.service';

/**
 * Evidencia mínima Avance 3 / S14: consumo de GET público desde Angular
 * sin token JWT. Muestra la respuesta JSON en la interfaz.
 */
@Component({
  selector: 'app-api-status',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './api-status.component.html',
  styleUrl: './api-status.component.css'
})
export class ApiStatusComponent implements OnInit {
  private readonly publicoService = inject(PublicoService);

  saludo?: Record<string, unknown>;
  estado?: Record<string, unknown>;
  cargando = true;
  error = '';
  ruta = `GET ${API_BASE_URL}/publico/saludo`;

  ngOnInit(): void {
    this.probar();
  }

  probar(): void {
    this.cargando = true;
    this.error = '';
    this.publicoService.saludo().subscribe({
      next: (data) => {
        this.saludo = data;
        this.publicoService.estado().subscribe({
          next: (est) => {
            this.estado = est;
            this.cargando = false;
          },
          error: () => {
            this.estado = undefined;
            this.cargando = false;
          }
        });
      },
      error: () => {
        this.error = 'No se pudo consumir el recurso público. ¿Backend activo en 8081?';
        this.cargando = false;
      }
    });
  }
}
