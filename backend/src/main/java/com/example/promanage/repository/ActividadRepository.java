package com.example.promanage.repository;

import com.example.promanage.model.Actividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActividadRepository extends JpaRepository<Actividad, Long> {

	@Query("SELECT a FROM Actividad a ORDER BY a.creadoEn DESC")
	List<Actividad> listarRecientes();

	@Query("""
			SELECT a FROM Actividad a
			WHERE a.proyectoId = :proyectoId
			ORDER BY a.creadoEn DESC
			""")
	List<Actividad> buscarPorProyecto(@Param("proyectoId") Long proyectoId);
}
