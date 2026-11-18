import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Actividad } from '../models/actividad.model';
import { ActividadService } from '../services/actividad.service';

@Component({
  selector: 'app-actividad',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './actividad.component.html',
  styleUrl: './actividad.component.css'
})
export class ActividadComponent implements OnInit {
  private readonly actividadService = inject(ActividadService);

  actividades: Actividad[] = [];
  cargando = true;
  error = '';
  origen = 'GET /api/actividades';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.actividadService.listarRecientes().subscribe({
      next: (data) => {
        this.actividades = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudo cargar el historial de actividad.';
        this.cargando = false;
      }
    });
  }

  tipoBadge(tipo: string): string {
    if (tipo === 'PRUEBA') {
      return 'text-bg-info';
    }
    if (tipo.includes('ELIMINADO')) {
      return 'text-bg-danger';
    }
    if (tipo.includes('CREADO') || tipo === 'NOTA') {
      return 'text-bg-success';
    }
    if (tipo.includes('COMPLETADO')) {
      return 'text-bg-primary';
    }
    return 'text-bg-secondary';
  }
}
