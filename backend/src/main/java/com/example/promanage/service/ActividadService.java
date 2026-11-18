package com.example.promanage.service;

import com.example.promanage.model.Actividad;
import com.example.promanage.repository.ActividadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActividadService {

	private final ActividadRepository actividadRepository;

	public ActividadService(ActividadRepository actividadRepository) {
		this.actividadRepository = actividadRepository;
	}

	@Transactional(readOnly = true)
	public List<Actividad> listarRecientes() {
		List<Actividad> todas = actividadRepository.listarRecientes();
		return todas.size() > 50 ? todas.subList(0, 50) : todas;
	}

	@Transactional(readOnly = true)
	public List<Actividad> porProyecto(Long proyectoId) {
		return actividadRepository.buscarPorProyecto(proyectoId);
	}

	@Transactional
	public Actividad registrar(String tipo, String detalle, String usuario, Long proyectoId) {
		return actividadRepository.save(new Actividad(tipo, detalle, usuario, proyectoId));
	}
}
