package com.sgr_project.demo.gasto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sgr_project.demo.gasto.entity.gasto_detalle;

public interface gasto_detalleRepository extends JpaRepository<gasto_detalle, Long> {

}
