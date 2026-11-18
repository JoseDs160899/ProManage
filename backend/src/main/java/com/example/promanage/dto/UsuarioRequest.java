package com.example.promanage.dto;

import jakarta.validation.constraints.NotBlank;

public record UsuarioRequest(
		@NotBlank String username,
		@NotBlank String password,
		@NotBlank String rol) {
}
