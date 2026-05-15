package com.sgr_project.demo.producto.repository;

import com.sgr_project.demo.producto.entity.gramaje;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface gramajeRepository extends JpaRepository<gramaje, Long> {
    boolean existsByDescripcion(String descripcion);

    @Query(value = "CALL gramagenesPorIdProducto(:idProducto)", nativeQuery = true)
    List<gramaje> findGramajesByProductoId(@Param("idProducto") Long idProducto);
}
