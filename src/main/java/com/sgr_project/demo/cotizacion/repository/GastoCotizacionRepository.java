package com.sgr_project.demo.cotizacion.repository;

import com.sgr_project.demo.cotizacion.entity.GastoCotizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GastoCotizacionRepository extends JpaRepository<GastoCotizacion, Long> {
    List<GastoCotizacion> findByCotizacionId(String idCotizacion);
}
