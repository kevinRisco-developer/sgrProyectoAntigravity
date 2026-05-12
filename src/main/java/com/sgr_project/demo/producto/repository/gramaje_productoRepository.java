package com.sgr_project.demo.producto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sgr_project.demo.producto.entity.gramaje_producto;
import java.util.List;

public interface gramaje_productoRepository extends JpaRepository<gramaje_producto, Long> {

    List<gramaje_producto> findByIdProducto(Long idProducto);
    List<gramaje_producto> findByIdGramaje(Long idGramaje);
    boolean existsByIdProductoAndIdGramaje(Long idProducto, Long idGramaje);
    void deleteByIdProducto(Long idProducto);
}
