package com.sgr_project.demo.producto.controller;

import com.sgr_project.demo.common.ApiResponse;
import com.sgr_project.demo.producto.dto.GramajeDto;
import com.sgr_project.demo.producto.service.GramajeAtomicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gramajes")
public class gramajeController {

    @Autowired
    private GramajeAtomicService gramajeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<GramajeDto>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok("Gramajes obtenidos", gramajeService.listarGramajes()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GramajeDto>> obtener(@PathVariable Long id) {
        return gramajeService.obtenerGramajePorId(id)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok("Gramaje encontrado", dto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GramajeDto>> crear(@RequestBody GramajeDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Gramaje creado exitosamente", gramajeService.crearGramaje(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GramajeDto>> actualizar(@PathVariable Long id, @RequestBody GramajeDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Gramaje actualizado", gramajeService.actualizarGramaje(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        gramajeService.eliminarGramaje(id);
        return ResponseEntity.ok(ApiResponse.ok("Gramaje eliminado"));
    }
}
