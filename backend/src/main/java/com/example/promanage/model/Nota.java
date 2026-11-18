package com.example.promanage.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDateTime;

/**
 * Nota / comentario asociado a un proyecto.
 */
@Entity
@Table(name = "notas")
public class Nota {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Column(nullable = false, length = 500)
	private String contenido;

	@Column(nullable = false, length = 50)
	private String autor;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "proyecto_id", nullable = false)
	private Proyecto proyecto;

	@PrePersist
	void onCreate() {
		if (creadoEn == null) {
			creadoEn = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getContenido() {
		return contenido;
	}

	public void setContenido(String contenido) {
		this.contenido = contenido;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public LocalDateTime getCreadoEn() {
		return creadoEn;
	}

	public void setCreadoEn(LocalDateTime creadoEn) {
		this.creadoEn = creadoEn;
	}

	/** No exponer la entidad lazy en JSON (provoca 500 → /error → 401 en el frontend). */
	@JsonIgnore
	public Proyecto getProyecto() {
		return proyecto;
	}

	public void setProyecto(Proyecto proyecto) {
		this.proyecto = proyecto;
	}

	@JsonProperty("proyectoId")
	public Long getProyectoId() {
		if (proyecto == null) {
			return null;
		}
		if (proyecto instanceof HibernateProxy proxy) {
			return (Long) proxy.getHibernateLazyInitializer().getIdentifier();
		}
		return proyecto.getId();
	}
}
