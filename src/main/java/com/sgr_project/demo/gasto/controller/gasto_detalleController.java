package com.sgr_project.demo.gasto.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sgr_project.demo.gasto.repository.gasto_detalleRepository;
import com.sgr_project.demo.gasto.entity.gasto_detalle;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/gasto_detalle")
@PreAuthorize("hasAnyRole('1', '2')")
public class gasto_detalleController {
    @Autowired
    private gasto_detalleRepository gasto_detalleRepository;

    @GetMapping
    public List<gasto_detalle> getAllGastoDetalles() {
        return gasto_detalleRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteGastoDetalle(@PathVariable Long id) {
        gasto_detalleRepository.deleteById(id);
    }

    @PostMapping
    public gasto_detalle createGastoDetalle(@RequestBody gasto_detalle gasto_detalle) {
        return gasto_detalleRepository.save(gasto_detalle);
    }

    @PutMapping("/{id}")
    public gasto_detalle updateGastoDetalle(@PathVariable Long id, @RequestBody gasto_detalle gastoDetalleDetails) {
        gasto_detalle gastoDetalle = gasto_detalleRepository.findById(id).orElse(null);
        if (gastoDetalle != null) {
            gastoDetalle.setId_detalle(gastoDetalleDetails.getId_detalle());
            gastoDetalle.setDescripcion(gastoDetalleDetails.getDescripcion());
            gastoDetalle.setObservacion(gastoDetalleDetails.getObservacion());
            gastoDetalle.setCosto(gastoDetalleDetails.getCosto());
            gastoDetalle.setEstado_pago(gastoDetalleDetails.getEstado_pago());
            gastoDetalle.setFecha_pago(gastoDetalleDetails.getFecha_pago());
            return gasto_detalleRepository.save(gastoDetalle);
        }
        return null;
    }
}
