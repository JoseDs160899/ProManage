package com.example.promanage.service;

import com.example.promanage.model.Actividad;
import com.example.promanage.repository.ActividadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActividadServiceTest {

	@Mock
	ActividadRepository actividadRepository;

	@InjectMocks
	ActividadService actividadService;

	@Test
	void registrar_debePersistirEvento() {
		when(actividadRepository.save(any())).thenAnswer(inv -> {
			Actividad a = inv.getArgument(0);
			a.setId(1L);
			return a;
		});

		Actividad guardada = actividadService.registrar(
				"PROYECTO_CREADO", "Se creó demo", "admin", 7L);

		assertThat(guardada.getId()).isEqualTo(1L);
		assertThat(guardada.getTipo()).isEqualTo("PROYECTO_CREADO");
		assertThat(guardada.getProyectoId()).isEqualTo(7L);
		verify(actividadRepository).save(any());
	}

	@Test
	void listarRecientes_debeLimitarA50() {
		List<Actividad> muchas = java.util.stream.IntStream.range(0, 60)
				.mapToObj(i -> new Actividad("T", "d" + i, "admin", 1L))
				.toList();
		when(actividadRepository.listarRecientes()).thenReturn(muchas);

		assertThat(actividadService.listarRecientes()).hasSize(50);
	}
}
