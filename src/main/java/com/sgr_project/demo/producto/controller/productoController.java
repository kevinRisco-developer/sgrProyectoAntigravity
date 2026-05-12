package com.sgr_project.demo.producto.controller;

import com.sgr_project.demo.common.ApiResponse;
import com.sgr_project.demo.producto.dto.GramajeDto;
import com.sgr_project.demo.producto.dto.ProductoDto;
import com.sgr_project.demo.producto.dto.ProductoRequestDto;
import com.sgr_project.demo.producto.service.ProductoOrchestratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class productoController {

    @Autowired
    private ProductoOrchestratorService productoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductoDto>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok("Productos obtenidos", productoService.listarProductos()));
    }

    @GetMapping("/activos")
    public ResponseEntity<ApiResponse<List<ProductoDto>>> listarActivos() {
        return ResponseEntity.ok(ApiResponse.ok("Productos activos", productoService.listarProductosActivos()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDto>> obtener(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok("Producto encontrado", dto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductoDto>> crear(@RequestBody ProductoRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Producto creado exitosamente", productoService.crearProductoConGramajes(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDto>> actualizar(@PathVariable Long id, @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Producto actualizado", productoService.actualizarProductoConGramajes(id, dto)));
    }

    @PatchMapping("/{id}/estado/{estado}")
    public ResponseEntity<ApiResponse<Void>> cambiarEstado(@PathVariable Long id, @PathVariable int estado) {
        productoService.cambiarEstadoProducto(id, estado);
        return ResponseEntity.ok(ApiResponse.ok(estado == 1 ? "Producto activado" : "Producto desactivado"));
    }

    // ─── Gramajes de un producto ────────────────────────────────────────────

    @GetMapping("/{id}/gramajes")
    public ResponseEntity<ApiResponse<List<GramajeDto>>> listarGramajes(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Gramajes del producto", productoService.listarGramajesPorProducto(id)));
    }

    @PostMapping("/{idProducto}/gramajes/{idGramaje}")
    public ResponseEntity<ApiResponse<Void>> asociarGramaje(@PathVariable Long idProducto, @PathVariable Long idGramaje) {
        productoService.asociarGramajeAProducto(idProducto, idGramaje);
        return ResponseEntity.ok(ApiResponse.ok("Gramaje asociado al producto"));
    }

    @DeleteMapping("/{idProducto}/gramajes/{idGramaje}")
    public ResponseEntity<ApiResponse<Void>> eliminarGramaje(@PathVariable Long idProducto, @PathVariable Long idGramaje) {
        productoService.eliminarAsociacionGramajeProducto(idProducto, idGramaje);
        return ResponseEntity.ok(ApiResponse.ok("Relación gramaje-producto eliminada"));
    }
}
