package com.example.promanage.service;

import com.example.promanage.model.Proyecto;
import com.example.promanage.model.Tarea;
import com.example.promanage.repository.ProyectoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

	@Mock
	ProyectoRepository proyectoRepository;

	@Mock
	ActividadService actividadService;

	@InjectMocks
	ProyectoService proyectoService;

	@Test
	void listar_debeDelegarEnRepositorio() {
		when(proyectoRepository.findAll()).thenReturn(List.of(proyecto(1L, "A")));

		assertThat(proyectoService.listar()).hasSize(1);
		verify(proyectoRepository).findAll();
	}

	@Test
	void crear_sinEstado_debeAsignarPendienteYRegistrarActividad() {
		Proyecto entrada = new Proyecto(null, "Nuevo", "Desc",
				LocalDate.now().plusDays(7), "ALTA", null);
		when(proyectoRepository.save(any())).thenAnswer(inv -> {
			Proyecto p = inv.getArgument(0);
			p.setId(10L);
			return p;
		});

		Proyecto creado = proyectoService.crear(entrada, "admin");

		assertThat(creado.getEstado()).isEqualTo("PENDIENTE");
		verify(actividadService).registrar(anyString(), anyString(), eq("admin"), eq(10L));
	}

	@Test
	void actualizar_siExiste_debeCopiarCamposYGuardar() {
		Proyecto existente = proyecto(1L, "Viejo");
		when(proyectoRepository.findById(1L)).thenReturn(Optional.of(existente));
		when(proyectoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Proyecto datos = new Proyecto(null, "Actualizado", "Nueva",
				LocalDate.now(), "ALTA", "COMPLETADA");

		Optional<Proyecto> resultado = proyectoService.actualizar(1L, datos, "admin");

		assertThat(resultado).isPresent();
		assertThat(resultado.get().getTitulo()).isEqualTo("Actualizado");
		verify(actividadService).registrar(anyString(), anyString(), eq("admin"), eq(1L));
	}

	@Test
	void actualizar_siNoExiste_debeRetornarEmpty() {
		when(proyectoRepository.findById(99L)).thenReturn(Optional.empty());

		assertThat(proyectoService.actualizar(99L, proyecto(null, "X"), "admin")).isEmpty();
		verify(proyectoRepository, never()).save(any());
	}

	@Test
	void eliminar_siExiste_debeBorrarYRetornarTrue() {
		when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto(1L, "A")));

		assertThat(proyectoService.eliminar(1L, "admin")).isTrue();
		verify(proyectoRepository).deleteById(1L);
	}

	@Test
	void eliminar_siNoExiste_debeRetornarFalse() {
		when(proyectoRepository.findById(99L)).thenReturn(Optional.empty());

		assertThat(proyectoService.eliminar(99L, "admin")).isFalse();
		verify(proyectoRepository, never()).deleteById(anyLong());
	}

	@Test
	void completarProyecto_debeCompletarProyectoYSusTareas() {
		Proyecto proyecto = proyecto(1L, "Con tareas");
		proyecto.getTareas().add(new Tarea(1L, "t1", false, proyecto));
		proyecto.getTareas().add(new Tarea(2L, "t2", false, proyecto));
		when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
		when(proyectoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		Optional<Proyecto> resultado = proyectoService.completarProyecto(1L, "admin");

		assertThat(resultado).isPresent();
		assertThat(resultado.get().getEstado()).isEqualTo("COMPLETADA");
		assertThat(resultado.get().getTareas()).allMatch(Tarea::isCompletada);
	}

	@Test
	void listarVencidos_debeDelegarConFechaActual() {
		when(proyectoRepository.buscarVencidos(any(LocalDate.class)))
				.thenReturn(List.of(proyecto(1L, "Vencido")));

		assertThat(proyectoService.listarVencidos()).hasSize(1);
	}

	private static Proyecto proyecto(Long id, String titulo) {
		return new Proyecto(id, titulo, "d", LocalDate.now(), "MEDIA", "PENDIENTE");
	}
}
