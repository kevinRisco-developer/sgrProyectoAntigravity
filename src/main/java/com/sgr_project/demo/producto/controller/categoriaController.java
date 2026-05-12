package com.sgr_project.demo.producto.controller;

import com.sgr_project.demo.common.ApiResponse;
import com.sgr_project.demo.producto.dto.CategoriaDto;
import com.sgr_project.demo.producto.service.CategoriaAtomicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class categoriaController {

    @Autowired
    private CategoriaAtomicService categoriaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoriaDto>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok("Categorías obtenidas", categoriaService.listarCategorias()));
    }

    @GetMapping("/activas")
    public ResponseEntity<ApiResponse<List<CategoriaDto>>> listarActivas() {
        return ResponseEntity.ok(ApiResponse.ok("Categorías activas", categoriaService.listarCategoriasActivas()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaDto>> obtener(@PathVariable Long id) {
        return categoriaService.obtenerCategoriaPorId(id)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok("Categoría encontrada", dto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoriaDto>> crear(@RequestBody CategoriaDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Categoría creada exitosamente", categoriaService.crearCategoria(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaDto>> actualizar(@PathVariable Long id, @RequestBody CategoriaDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Categoría actualizada", categoriaService.actualizarCategoria(id, dto)));
    }

    @PatchMapping("/{id}/estado/{estado}")
    public ResponseEntity<ApiResponse<Void>> cambiarEstado(@PathVariable Long id, @PathVariable int estado) {
        categoriaService.cambiarEstadoCategoria(id, estado);
        return ResponseEntity.ok(ApiResponse.ok(estado == 1 ? "Categoría activada" : "Categoría desactivada"));
    }
}
