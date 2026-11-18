package com.example.promanage.dto;

/** Resumen agregado para el dashboard de reportes. */
public record ResumenResponse(
		long totalProyectos,
		long pendientes,
		long enProgreso,
		long completados,
		long vencidos,
		long totalTareas,
		long tareasPendientes,
		long tareasCompletadas,
		long totalOperadores) {
}
