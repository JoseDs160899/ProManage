package com.example.promanage.repository;

import com.example.promanage.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotaRepository extends JpaRepository<Nota, Long> {

	@Query("""
			SELECT n FROM Nota n
			JOIN FETCH n.proyecto
			WHERE n.proyecto.id = :proyectoId
			ORDER BY n.creadoEn DESC
			""")
	List<Nota> buscarPorProyecto(@Param("proyectoId") Long proyectoId);
}
