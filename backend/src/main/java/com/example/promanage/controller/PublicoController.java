package com.example.promanage.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Endpoints públicos (sin JWT). Evidencia mínima de integración S14/Avance 3:
 * consumo desde Angular de GET /api/publico/saludo.
 */
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

	@GetMapping("/saludo")
	public Map<String, Object> saludo() {
		return Map.of(
				"mensaje", "API ProManage operativa",
				"estado", "publico",
				"aplicacion", "ProManage",
				"version", "avance-3",
				"timestamp", Instant.now().toString());
	}

	@GetMapping("/estado")
	public Map<String, Object> estado() {
		return Map.of(
				"backend", "UP",
				"seguridad", "JWT",
				"persistencia", "MySQL",
				"puerto", 8081);
	}
}
