import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Tarea } from '../models/tarea.model';
import { TareaService } from '../services/tarea.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-mis-tareas',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './mis-tareas.component.html',
  styleUrl: './mis-tareas.component.css'
})
export class MisTareasComponent implements OnInit {
  private readonly tareaService = inject(TareaService);
  private readonly authService = inject(AuthService);

  tareas: Tarea[] = [];
  cargando = true;
  error = '';

  get username(): string {
    return this.authService.username;
  }

  get esAdmin(): boolean {
    return this.authService.esAdmin;
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.tareaService.listarMias().subscribe({
      next: (data) => {
        this.tareas = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudieron cargar tus tareas asignadas.';
        this.cargando = false;
      }
    });
  }

  completar(tarea: Tarea): void {
    if (!tarea.id || tarea.completada) {
      return;
    }
    this.tareaService.completar(tarea.id, true).subscribe({
      next: () => this.cargar(),
      error: (err) => {
        this.error = err.status === 403
          ? 'No tienes permiso para esta operación.'
          : 'No se pudo completar la tarea.';
      }
    });
  }
}
