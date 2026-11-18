package com.example.promanage.controller;

import com.example.promanage.model.Actividad;
import com.example.promanage.service.ActividadService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/actividades")
public class ActividadController {

	private final ActividadService actividadService;

	public ActividadController(ActividadService actividadService) {
		this.actividadService = actividadService;
	}

	@GetMapping
	public List<Actividad> listar() {
		return actividadService.listarRecientes();
	}

	@GetMapping("/proyecto/{proyectoId}")
	public List<Actividad> porProyecto(@PathVariable Long proyectoId) {
		return actividadService.porProyecto(proyectoId);
	}
}
