package com.sgr_project.demo.producto.repository;

import com.sgr_project.demo.producto.entity.gramaje;
import org.springframework.data.jpa.repository.JpaRepository;

public interface gramajeRepository extends JpaRepository<gramaje, Long> {
    boolean existsByDescripcion(String descripcion);
}
