package com.sgr_project.demo.producto.controller;

import org.springframework.web.bind.annotation.RestController;
import com.sgr_project.demo.producto.entity.gramaje_producto;
import com.sgr_project.demo.producto.repository.gramaje_productoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

@RestController
@RequestMapping("/gramaje_producto")
public class gramaje_productoController {
    @Autowired
    private gramaje_productoRepository gramaje_productoRepository;

    @GetMapping
    public List<gramaje_producto> getAllGramajeProductos() {
        return gramaje_productoRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteGramajeProducto(@PathVariable Long id) {
        gramaje_productoRepository.deleteById(id);
    }

    @PostMapping
    public gramaje_producto createGramajeProducto(@RequestBody gramaje_producto gramaje_producto) {
        return gramaje_productoRepository.save(gramaje_producto);
    }

    @PutMapping("/{id}")
    public gramaje_producto updateGramajeProducto(@PathVariable Long id,
            @RequestBody gramaje_producto gramaje_productoDetails) {
        gramaje_producto gramaje_producto = gramaje_productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("GramajeProducto no encontrado con id: " + id));
        gramaje_producto.setIdProducto(gramaje_productoDetails.getIdProducto());
        gramaje_producto.setIdGramaje(gramaje_productoDetails.getIdGramaje());
        return gramaje_productoRepository.save(gramaje_producto);
    }
}
