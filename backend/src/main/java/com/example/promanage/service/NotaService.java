package com.example.promanage.service;

import com.example.promanage.model.Nota;
import com.example.promanage.model.Proyecto;
import com.example.promanage.repository.NotaRepository;
import com.example.promanage.repository.ProyectoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NotaService {

	private final NotaRepository notaRepository;
	private final ProyectoRepository proyectoRepository;
	private final ActividadService actividadService;

	public NotaService(
			NotaRepository notaRepository,
			ProyectoRepository proyectoRepository,
			ActividadService actividadService) {
		this.notaRepository = notaRepository;
		this.proyectoRepository = proyectoRepository;
		this.actividadService = actividadService;
	}

	@Transactional(readOnly = true)
	public List<Nota> listarPorProyecto(Long proyectoId) {
		return notaRepository.buscarPorProyecto(proyectoId);
	}

	@Transactional
	public Optional<Nota> crear(Long proyectoId, String contenido, String autor) {
		return proyectoRepository.findById(proyectoId).map(proyecto -> {
			Nota nota = new Nota();
			nota.setContenido(contenido);
			nota.setAutor(autor);
			nota.setProyecto(proyecto);
			Nota guardada = notaRepository.save(nota);
			actividadService.registrar(
					"NOTA",
					"Nota agregada en proyecto: " + proyecto.getTitulo(),
					autor,
					proyectoId);
			return guardada;
		});
	}

	@Transactional
	public boolean eliminar(Long notaId, String usuario) {
		Optional<Nota> opt = notaRepository.findById(notaId);
		if (opt.isEmpty()) {
			return false;
		}
		Nota nota = opt.get();
		Long proyectoId = nota.getProyecto().getId();
		String titulo = nota.getProyecto().getTitulo();
		notaRepository.deleteById(notaId);
		actividadService.registrar("NOTA", "Nota eliminada en proyecto: " + titulo, usuario, proyectoId);
		return true;
	}
}
