package com.sgr_project.demo.producto.repository;

import com.sgr_project.demo.producto.entity.producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface productoRepository extends JpaRepository<producto, Long> {
    List<producto> findByEstado(int estado);
    List<producto> findByIdCategoria(int idCategoria);
    List<producto> findByEstadoAndIdCategoria(int estado, int idCategoria);
}
