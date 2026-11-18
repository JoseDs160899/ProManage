package com.example.promanage.service;

import com.example.promanage.model.Nota;
import com.example.promanage.model.Proyecto;
import com.example.promanage.repository.NotaRepository;
import com.example.promanage.repository.ProyectoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotaServiceTest {

	@Mock
	NotaRepository notaRepository;

	@Mock
	ProyectoRepository proyectoRepository;

	@Mock
	ActividadService actividadService;

	@InjectMocks
	NotaService notaService;

	@Test
	void crear_siProyectoExiste_debeGuardarYRegistrarActividad() {
		Proyecto proyecto = new Proyecto(5L, "Demo", "d", LocalDate.now(), "MEDIA", "PENDIENTE");
		when(proyectoRepository.findById(5L)).thenReturn(Optional.of(proyecto));
		when(notaRepository.save(any())).thenAnswer(inv -> {
			Nota n = inv.getArgument(0);
			n.setId(1L);
			return n;
		});

		Optional<Nota> resultado = notaService.crear(5L, "Avance de prueba", "admin");

		assertThat(resultado).isPresent();
		assertThat(resultado.get().getContenido()).isEqualTo("Avance de prueba");
		assertThat(resultado.get().getAutor()).isEqualTo("admin");
		verify(actividadService).registrar(eq("NOTA"), anyString(), eq("admin"), eq(5L));
	}

	@Test
	void crear_siProyectoNoExiste_debeRetornarEmpty() {
		when(proyectoRepository.findById(99L)).thenReturn(Optional.empty());

		assertThat(notaService.crear(99L, "x", "admin")).isEmpty();
	}
}
