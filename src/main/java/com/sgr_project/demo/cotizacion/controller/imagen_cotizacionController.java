package com.sgr_project.demo.cotizacion.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sgr_project.demo.cotizacion.entity.imagen_cotizacion;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import com.sgr_project.demo.cotizacion.repository.imagen_cotizacionRepository;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/imagen_cotizacion")

public class imagen_cotizacionController {
    @Autowired
    private imagen_cotizacionRepository imagen_cotizacionRepository;

    @GetMapping
    public List<imagen_cotizacion> getAllImagenCotizaciones() {
        return imagen_cotizacionRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteImagenCotizacion(@PathVariable Long id) {
        imagen_cotizacionRepository.deleteById(id);
    }

    @PostMapping
    public void createImagenCotizacion(@RequestBody imagen_cotizacion imagen_cotizacion) {
        imagen_cotizacionRepository.save(imagen_cotizacion);
    }

    @PutMapping("/{id}")
    public void updateImagenCotizacion(@PathVariable Long id, @RequestBody imagen_cotizacion imagen_cotizacion) {
        imagen_cotizacion.setId_cotizacion(imagen_cotizacion.getId_cotizacion());
        imagen_cotizacion.setTitulo(imagen_cotizacion.getTitulo());
        imagen_cotizacion.setUrl_imagen(imagen_cotizacion.getUrl_imagen());
        imagen_cotizacionRepository.save(imagen_cotizacion);
    }
}