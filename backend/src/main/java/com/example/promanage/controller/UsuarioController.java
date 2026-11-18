package com.example.promanage.controller;

import com.example.promanage.dto.UsuarioRequest;
import com.example.promanage.model.Usuario;
import com.example.promanage.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * Gestión de usuarios/operadores. Listado de operadores (ADMIN/OPERADOR)
 * y alta de usuarios (solo ADMIN vía SecurityConfig).
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private static final Set<String> ROLES_VALIDOS = Set.of("ADMIN", "OPERADOR");

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/operadores")
	public List<Usuario> listarOperadores() {
		return usuarioRepository.listarOperadores();
	}

	@GetMapping
	public List<Usuario> listarTodos() {
		return usuarioRepository.listarTodos();
	}

	@PostMapping
	public ResponseEntity<?> crear(@Valid @RequestBody UsuarioRequest request) {
		String rol = request.rol().trim().toUpperCase();
		if (!ROLES_VALIDOS.contains(rol)) {
			return ResponseEntity.badRequest().body(java.util.Map.of(
					"error", "Rol inválido. Use ADMIN u OPERADOR"));
		}
		if (usuarioRepository.existsByUsername(request.username().trim())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of(
					"error", "El username ya existe"));
		}
		Usuario creado = usuarioRepository.save(new Usuario(
				null,
				request.username().trim(),
				passwordEncoder.encode(request.password()),
				rol));
		return ResponseEntity.status(HttpStatus.CREATED).body(creado);
	}
}
