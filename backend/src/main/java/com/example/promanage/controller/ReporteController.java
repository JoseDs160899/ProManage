package com.example.promanage.controller;

import com.example.promanage.dto.ResumenResponse;
import com.example.promanage.repository.ProyectoRepository;
import com.example.promanage.repository.TareaRepository;
import com.example.promanage.repository.UsuarioRepository;
import com.example.promanage.service.ProyectoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

	private final ProyectoRepository proyectoRepository;
	private final ProyectoService proyectoService;
	private final TareaRepository tareaRepository;
	private final UsuarioRepository usuarioRepository;

	public ReporteController(
			ProyectoRepository proyectoRepository,
			ProyectoService proyectoService,
			TareaRepository tareaRepository,
			UsuarioRepository usuarioRepository) {
		this.proyectoRepository = proyectoRepository;
		this.proyectoService = proyectoService;
		this.tareaRepository = tareaRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@GetMapping("/resumen")
	public ResumenResponse resumen() {
		return new ResumenResponse(
				proyectoRepository.count(),
				proyectoRepository.contarPorEstado("PENDIENTE"),
				proyectoRepository.contarPorEstado("EN_PROGRESO"),
				proyectoRepository.contarPorEstado("COMPLETADA"),
				proyectoService.contarVencidos(),
				tareaRepository.count(),
				tareaRepository.contarPendientes(),
				tareaRepository.contarCompletadas(),
				usuarioRepository.contarOperadores());
	}
}
