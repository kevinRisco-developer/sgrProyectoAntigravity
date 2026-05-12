package com.sgr_project.demo.cotizacion.repository;

import com.sgr_project.demo.cotizacion.entity.TipoUnidad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TipoUnidadRepository extends JpaRepository<TipoUnidad, Integer> {
    List<TipoUnidad> findByTipoContainingIgnoreCase(String tipo);
}
