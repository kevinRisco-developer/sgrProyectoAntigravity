package com.sgr_project.demo.solicitud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sgr_project.demo.solicitud.entity.solicitud_cotizacion_web;
import com.sgr_project.demo.solicitud.repository.solicitud_cotizacion_webRepository;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/solicitudes")

public class solicitud_cotizacion_webController {
    @Autowired
    private solicitud_cotizacion_webRepository solicitudRepository;

    @GetMapping
    public List<solicitud_cotizacion_web> getAllSolicitudes() {
        return solicitudRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteSolicitud(@PathVariable Long id) {
        solicitudRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public solicitud_cotizacion_web updateSolicitud(@PathVariable Long id,
            @RequestBody solicitud_cotizacion_web solicitud) {
        solicitud_cotizacion_web soli = solicitudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada con id: " + id));
        soli.setId_cliente(solicitud.getId_cliente());
        soli.setId_producto(solicitud.getId_producto());
        soli.setId_gramaje(solicitud.getId_gramaje());
        soli.setUnidad(solicitud.getUnidad());
        soli.setCantidad(solicitud.getCantidad());
        soli.setDescripcion(solicitud.getDescripcion());
        soli.setFecha(solicitud.getFecha());
        soli.setEstado(solicitud.getEstado());
        soli.setId_vendedor_asignado(solicitud.getId_vendedor_asignado());
        return solicitudRepository.save(soli);

    }

    @PostMapping
    public solicitud_cotizacion_web createSolicitud(@RequestBody solicitud_cotizacion_web solicitud) {
        return solicitudRepository.save(solicitud);
    }
}
