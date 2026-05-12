package com.sgr_project.demo.producto.repository;

import com.sgr_project.demo.producto.entity.categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface categoriaRepository extends JpaRepository<categoria, Long> {
    List<categoria> findByEstado(int estado);
    boolean existsByNombre(String nombre);
}
