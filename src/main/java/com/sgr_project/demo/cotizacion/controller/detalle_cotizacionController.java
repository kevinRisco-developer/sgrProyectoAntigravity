package com.sgr_project.demo.cotizacion.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.sgr_project.demo.cotizacion.repository.DetalleCotizacionRepository;
import com.sgr_project.demo.cotizacion.entity.detalle_cotizacion;
import java.util.List;

@RestController
@RequestMapping("/api/detalles-cotizacion")
public class detalle_cotizacionController {
    
    @Autowired
    private DetalleCotizacionRepository repository;

    @GetMapping
    @PreAuthorize("hasAnyRole('1', '2')")
    public List<detalle_cotizacion> listar() {
        return repository.findAll();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('2')")
    public void eliminar(@PathVariable Integer id) {
        repository.deleteById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('2')")
    public detalle_cotizacion actualizar(@PathVariable Integer id,
            @RequestBody detalle_cotizacion detalles) {
        detalle_cotizacion entity = repository.findById(id).orElse(null);
        if (entity != null) {
            entity.setIdCotizacion(detalles.getIdCotizacion());
            entity.setIdProducto(detalles.getIdProducto());
            entity.setIdTipoUnidad(detalles.getIdTipoUnidad());
            entity.setCantidad(detalles.getCantidad());
            entity.setDescripcion(detalles.getDescripcion());
            entity.setSubtotal(detalles.getSubtotal());
            return repository.save(entity);
        }
        return null;
    }

    @PostMapping
    @PreAuthorize("hasRole('2')")
    public detalle_cotizacion crear(@RequestBody detalle_cotizacion entity) {
        return repository.save(entity);
    }
}
