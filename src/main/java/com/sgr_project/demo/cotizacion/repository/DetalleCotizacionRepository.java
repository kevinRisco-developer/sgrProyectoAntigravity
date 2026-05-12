package com.sgr_project.demo.cotizacion.repository;

import com.sgr_project.demo.cotizacion.entity.detalle_cotizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleCotizacionRepository extends JpaRepository<detalle_cotizacion, Integer> {
    List<detalle_cotizacion> findByIdCotizacion(String idCotizacion);
}
