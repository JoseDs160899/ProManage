package com.example.promanage.dto;

import jakarta.validation.constraints.NotBlank;

public record NotaRequest(@NotBlank String contenido) {
}
