import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReporteService, ResumenReporte } from '../services/reporte.service';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './reportes.component.html',
  styleUrl: './reportes.component.css'
})
export class ReportesComponent implements OnInit {
  private readonly reporteService = inject(ReporteService);

  resumen?: ResumenReporte;
  cargando = true;
  error = '';
  origen = 'GET /api/reportes/resumen (JWT + MySQL)';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.reporteService.resumen().subscribe({
      next: (data) => {
        this.resumen = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudo cargar el resumen. Verifica backend y token JWT.';
        this.cargando = false;
      }
    });
  }
}
