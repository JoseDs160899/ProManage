import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Proyecto } from '../models/proyecto.model';
import { ProyectoService } from '../services/proyecto.service';

@Component({
  selector: 'app-vencidos',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './vencidos.component.html',
  styleUrl: './vencidos.component.css'
})
export class VencidosComponent implements OnInit {
  private readonly proyectoService = inject(ProyectoService);

  proyectos: Proyecto[] = [];
  cargando = true;
  error = '';
  origen = 'GET /api/projects/vencidos (JPQL)';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.proyectoService.listarVencidos().subscribe({
      next: (data) => {
        this.proyectos = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudieron cargar los proyectos vencidos.';
        this.cargando = false;
      }
    });
  }

  diasAtraso(fecha?: string): number {
    if (!fecha) {
      return 0;
    }
    const hoy = new Date();
    hoy.setHours(0, 0, 0, 0);
    const limite = new Date(fecha);
    limite.setHours(0, 0, 0, 0);
    return Math.max(0, Math.floor((hoy.getTime() - limite.getTime()) / 86400000));
  }

  prioridadBadge(prioridad: string): string {
    switch (prioridad) {
      case 'ALTA':
        return 'text-bg-danger';
      case 'MEDIA':
        return 'text-bg-warning';
      default:
        return 'text-bg-success';
    }
  }

  estadoBadge(estado: string): string {
    switch (estado) {
      case 'EN_PROGRESO':
        return 'text-bg-primary';
      default:
        return 'text-bg-secondary';
    }
  }
}
