package com.example.promanage.controller;

import com.example.promanage.model.Proyecto;
import com.example.promanage.service.ProyectoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProyectoController {

	private final ProyectoService proyectoService;

	public ProyectoController(ProyectoService proyectoService) {
		this.proyectoService = proyectoService;
	}

	@GetMapping
	public List<Proyecto> listar() {
		return proyectoService.listar();
	}

	/** Rutas literales ANTES de /{id} para evitar que "vencidos" se interprete como Long. */
	@GetMapping("/buscar")
	public List<Proyecto> buscar(@RequestParam("texto") String texto) {
		return proyectoService.buscarPorTitulo(texto);
	}

	@GetMapping("/estado/{estado}")
	public List<Proyecto> porEstado(@PathVariable String estado) {
		return proyectoService.buscarPorEstado(estado);
	}

	@GetMapping("/prioridad/{prioridad}")
	public List<Proyecto> porPrioridad(@PathVariable String prioridad) {
		return proyectoService.buscarPorPrioridad(prioridad);
	}

	@GetMapping("/vencidos")
	public List<Proyecto> vencidos() {
		return proyectoService.listarVencidos();
	}

	@GetMapping("/contar/{estado}")
	public Map<String, Object> contar(@PathVariable String estado) {
		return Map.of("estado", estado, "total", proyectoService.contarPorEstado(estado));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Proyecto> obtener(@PathVariable Long id) {
		return proyectoService.obtenerPorId(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Proyecto> crear(
			@Valid @RequestBody Proyecto proyecto,
			Authentication authentication) {
		String user = authentication != null ? authentication.getName() : "sistema";
		Proyecto creado = proyectoService.crear(proyecto, user);
		return ResponseEntity.status(HttpStatus.CREATED).body(creado);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Proyecto> actualizar(
			@PathVariable Long id,
			@Valid @RequestBody Proyecto proyecto,
			Authentication authentication) {
		String user = authentication != null ? authentication.getName() : "sistema";
		return proyectoService.actualizar(id, proyecto, user)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PatchMapping("/{id}/completar")
	public ResponseEntity<Proyecto> completar(
			@PathVariable Long id,
			Authentication authentication) {
		String user = authentication != null ? authentication.getName() : "sistema";
		return proyectoService.completarProyecto(id, user)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(
			@PathVariable Long id,
			Authentication authentication) {
		String user = authentication != null ? authentication.getName() : "sistema";
		boolean eliminado = proyectoService.eliminar(id, user);
		return eliminado
				? ResponseEntity.noContent().build()
				: ResponseEntity.notFound().build();
	}
}
