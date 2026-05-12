package com.sgr_project.demo.cotizacion.controller;

import com.sgr_project.demo.common.ApiResponse;
import com.sgr_project.demo.cotizacion.dto.CotizacionDto;
import com.sgr_project.demo.cotizacion.dto.CotizacionRequestDto;
import com.sgr_project.demo.cotizacion.service.CotizacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
public class cotizacionController {

    @Autowired
    private CotizacionService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<CotizacionDto>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok("Cotizaciones obtenidas", service.listarTodas()));
    }

    @PostMapping
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<CotizacionDto>> crear(@RequestBody CotizacionRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Cotización creada exitosamente", service.crear(dto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<CotizacionDto>> actualizar(@PathVariable String id, @RequestBody CotizacionRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Cotización actualizada", service.actualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable String id) {
        service.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok("Cotización eliminada"));
    }
}
