package com.example.promanage.controller;

import com.example.promanage.dto.NotaRequest;
import com.example.promanage.model.Nota;
import com.example.promanage.service.NotaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notas")
public class NotaController {

	private final NotaService notaService;

	public NotaController(NotaService notaService) {
		this.notaService = notaService;
	}

	@GetMapping("/proyecto/{proyectoId}")
	public List<Nota> listar(@PathVariable Long proyectoId) {
		return notaService.listarPorProyecto(proyectoId);
	}

	@PostMapping("/proyecto/{proyectoId}")
	public ResponseEntity<Nota> crear(
			@PathVariable Long proyectoId,
			@Valid @RequestBody NotaRequest request,
			Authentication authentication) {
		return notaService.crear(proyectoId, request.contenido(), authentication.getName())
				.map(n -> ResponseEntity.status(HttpStatus.CREATED).body(n))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication authentication) {
		return notaService.eliminar(id, authentication.getName())
				? ResponseEntity.noContent().build()
				: ResponseEntity.notFound().build();
	}
}
