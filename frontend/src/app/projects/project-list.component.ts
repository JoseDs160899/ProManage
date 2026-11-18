import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Proyecto } from '../models/proyecto.model';
import { ProyectoService } from '../services/proyecto.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-project-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './project-list.component.html',
  styleUrl: './project-list.component.css'
})
export class ProjectListComponent implements OnInit {
  private readonly proyectoService = inject(ProyectoService);
  private readonly authService = inject(AuthService);

  proyectos: Proyecto[] = [];
  cargando = true;
  error = '';
  textoBusqueda = '';
  filtroEstado = '';
  origenConsulta = 'GET /api/projects';

  get esAdmin(): boolean {
    return this.authService.esAdmin;
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.origenConsulta = 'GET /api/projects';
    this.proyectoService.listar().subscribe({
      next: (data: Proyecto[]) => {
        this.proyectos = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudo cargar la lista. Verifica que el backend este en el puerto 8081.';
        this.cargando = false;
      }
    });
  }

  buscar(): void {
    const texto = this.textoBusqueda.trim();
    if (!texto) {
      this.cargar();
      return;
    }
    this.cargando = true;
    this.error = '';
    this.filtroEstado = '';
    this.origenConsulta = `GET /api/projects/buscar?texto=${texto} (JPQL)`;
    this.proyectoService.buscar(texto).subscribe({
      next: (data) => {
        this.proyectos = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudo ejecutar la búsqueda JPQL.';
        this.cargando = false;
      }
    });
  }

  filtrarEstado(estado: string): void {
    this.filtroEstado = estado;
    this.textoBusqueda = '';
    if (!estado) {
      this.cargar();
      return;
    }
    this.cargando = true;
    this.error = '';
    this.origenConsulta = `GET /api/projects/estado/${estado} (JPQL)`;
    this.proyectoService.porEstado(estado).subscribe({
      next: (data) => {
        this.proyectos = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudo filtrar por estado.';
        this.cargando = false;
      }
    });
  }

  get total(): number {
    return this.proyectos.length;
  }

  get enProgreso(): number {
    return this.proyectos.filter((p) => p.estado === 'EN_PROGRESO').length;
  }

  get completados(): number {
    return this.proyectos.filter((p) => p.estado === 'COMPLETADA').length;
  }

  get pendientes(): number {
    return this.proyectos.filter((p) => p.estado === 'PENDIENTE').length;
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
      case 'COMPLETADA':
        return 'text-bg-success';
      default:
        return 'text-bg-secondary';
    }
  }

  etiquetaPrioridad(prioridad: string): string {
    switch (prioridad) {
      case 'ALTA':
        return 'Alta';
      case 'MEDIA':
        return 'Media';
      default:
        return 'Baja';
    }
  }

  etiquetaEstado(estado: string): string {
    switch (estado) {
      case 'EN_PROGRESO':
        return 'En progreso';
      case 'COMPLETADA':
        return 'Completada';
      default:
        return 'Pendiente';
    }
  }
}
