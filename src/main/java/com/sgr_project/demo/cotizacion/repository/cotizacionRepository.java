package com.sgr_project.demo.cotizacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sgr_project.demo.cotizacion.entity.cotizacion;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface cotizacionRepository extends JpaRepository<cotizacion, String> {

    @Modifying
    @Query(value = "INSERT INTO cotizacion (id_cliente, id_vendedor, fecha_emision, dias_credito, subtotal, total_gastos, total_final, estado, observacion) " +
                   "VALUES (:idCli, :idVen, :fecha, :dias, :sub, :gastos, :total, :est, :obs)", nativeQuery = true)
    void insertarCotizacionSinId(
        @Param("idCli") Long idCli,
        @Param("idVen") Long idVen,
        @Param("fecha") LocalDateTime fecha,
        @Param("dias") Integer dias,
        @Param("sub") Double sub,
        @Param("gastos") Double gastos,
        @Param("total") Double total,
        @Param("est") Integer est,
        @Param("obs") String obs
    );

    java.util.List<cotizacion> findByIdVendedorOrderByFechaEmisionDesc(Long idVendedor);
}
