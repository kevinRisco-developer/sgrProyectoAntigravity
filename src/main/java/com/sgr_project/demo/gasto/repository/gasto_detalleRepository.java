package com.sgr_project.demo.gasto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sgr_project.demo.gasto.entity.gasto_detalle;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface gasto_detalleRepository extends JpaRepository<gasto_detalle, Long> {

    @Query("""
                SELECT g
                FROM gasto_detalle g
                WHERE g.idDetalle IN (
                    SELECT d.id
                    FROM detalle_cotizacion d
                    WHERE d.idCotizacion = :idCotizacion
                )
            """)
    List<gasto_detalle> findByCotizacionId(@Param("idCotizacion") String idCotizacion);

    @Query("""
                SELECT g
                FROM gasto_detalle g
                WHERE g.idDetalle = :idDetalle
            """)
    List<gasto_detalle> findByIdDetalleCustom(@Param("idDetalle") Long idDetalle);

    List<gasto_detalle> findByIdDetalle(Long idDetalle);
}
