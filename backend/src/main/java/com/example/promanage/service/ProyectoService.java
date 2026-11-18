package com.example.promanage.service;

import com.example.promanage.model.Proyecto;
import com.example.promanage.model.Tarea;
import com.example.promanage.repository.ProyectoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ProyectoService {

	private final ProyectoRepository proyectoRepository;
	private final ActividadService actividadService;

	public ProyectoService(ProyectoRepository proyectoRepository, ActividadService actividadService) {
		this.proyectoRepository = proyectoRepository;
		this.actividadService = actividadService;
	}

	@Transactional(readOnly = true)
	public List<Proyecto> listar() {
		return proyectoRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Optional<Proyecto> obtenerPorId(Long id) {
		return proyectoRepository.findById(id);
	}

	@Transactional(readOnly = true)
	public List<Proyecto> buscarPorTitulo(String texto) {
		return proyectoRepository.buscarPorTitulo(texto);
	}

	@Transactional(readOnly = true)
	public List<Proyecto> buscarPorEstado(String estado) {
		return proyectoRepository.buscarPorEstado(estado);
	}

	@Transactional(readOnly = true)
	public List<Proyecto> buscarPorPrioridad(String prioridad) {
		return proyectoRepository.buscarPorPrioridad(prioridad);
	}

	@Transactional(readOnly = true)
	public List<Proyecto> listarVencidos() {
		return proyectoRepository.buscarVencidos(LocalDate.now());
	}

	@Transactional(readOnly = true)
	public long contarVencidos() {
		return proyectoRepository.contarVencidos(LocalDate.now());
	}

	@Transactional(readOnly = true)
	public long contarPorEstado(String estado) {
		return proyectoRepository.contarPorEstado(estado);
	}

	@Transactional
	public Proyecto crear(Proyecto proyecto, String usuario) {
		proyecto.setId(null);
		if (proyecto.getEstado() == null || proyecto.getEstado().isBlank()) {
			proyecto.setEstado("PENDIENTE");
		}
		Proyecto guardado = proyectoRepository.save(proyecto);
		actividadService.registrar(
				"PROYECTO_CREADO",
				"Se creó el proyecto: " + guardado.getTitulo(),
				usuario != null ? usuario : "sistema",
				guardado.getId());
		return guardado;
	}

	@Transactional
	public Optional<Proyecto> actualizar(Long id, Proyecto datos, String usuario) {
		return proyectoRepository.findById(id).map(existente -> {
			existente.setTitulo(datos.getTitulo());
			existente.setDescripcion(datos.getDescripcion());
			existente.setFechaVencimiento(datos.getFechaVencimiento());
			existente.setPrioridad(datos.getPrioridad());
			if (datos.getEstado() != null && !datos.getEstado().isBlank()) {
				existente.setEstado(datos.getEstado());
			}
			Proyecto guardado = proyectoRepository.save(existente);
			actividadService.registrar(
					"PROYECTO_ACTUALIZADO",
					"Se actualizó el proyecto: " + guardado.getTitulo(),
					usuario != null ? usuario : "sistema",
					guardado.getId());
			return guardado;
		});
	}

	@Transactional
	public boolean eliminar(Long id, String usuario) {
		Optional<Proyecto> opt = proyectoRepository.findById(id);
		if (opt.isEmpty()) {
			return false;
		}
		String titulo = opt.get().getTitulo();
		proyectoRepository.deleteById(id);
		actividadService.registrar(
				"PROYECTO_ELIMINADO",
				"Se eliminó el proyecto: " + titulo,
				usuario != null ? usuario : "sistema",
				id);
		return true;
	}

	@Transactional
	public Optional<Proyecto> completarProyecto(Long id, String usuario) {
		return proyectoRepository.findById(id).map(proyecto -> {
			proyecto.setEstado("COMPLETADA");
			for (Tarea tarea : proyecto.getTareas()) {
				tarea.setCompletada(true);
			}
			Proyecto guardado = proyectoRepository.save(proyecto);
			actividadService.registrar(
					"PROYECTO_COMPLETADO",
					"Se completó el proyecto y sus tareas: " + guardado.getTitulo(),
					usuario != null ? usuario : "sistema",
					guardado.getId());
			return guardado;
		});
	}
}
