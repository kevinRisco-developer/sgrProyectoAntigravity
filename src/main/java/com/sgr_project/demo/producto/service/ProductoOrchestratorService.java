package com.sgr_project.demo.producto.service;

import com.sgr_project.demo.producto.dto.*;
import com.sgr_project.demo.producto.entity.gramaje_producto;
import com.sgr_project.demo.producto.entity.producto;
import com.sgr_project.demo.producto.repository.categoriaRepository;
import com.sgr_project.demo.producto.repository.gramaje_productoRepository;
import com.sgr_project.demo.producto.repository.productoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * SERVICIO ORQUESTADOR — Gestión de Productos con sus relaciones (Categoría +
 * Gramajes).
 * Coordina múltiples servicios atómicos.
 */
@Service
public class ProductoOrchestratorService {

    @Autowired
    private productoRepository productoRep;

    @Autowired
    private categoriaRepository categoriaRep;

    @Autowired
    private gramaje_productoRepository gramajeProductoRep;

    @Autowired
    private GramajeAtomicService gramajeAtomicService;

    // ─── Consultas ─────────────────────────────────────────────────────────

    public List<ProductoDto> listarProductos() {
        return productoRep.findAll().stream()
                .map(this::enriquecerProducto)
                .collect(Collectors.toList());
    }

    public List<ProductoDto> listarProductosActivos() {
        return productoRep.findByEstado(1).stream()
                .map(this::enriquecerProducto)
                .collect(Collectors.toList());
    }

    public Optional<ProductoDto> obtenerProductoPorId(Long id) {
        return productoRep.findById(id).map(this::enriquecerProducto);
    }

    // ─── Creación (Producto + Gramajes en un solo request) ─────────────────

    @Transactional
    public ProductoDto crearProductoConGramajes(ProductoRequestDto request) {
        // 1. Validar que la categoría existe
        categoriaRep.findById((long) request.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + request.getIdCategoria()));

        // 2. Crear el producto
        producto p = new producto();
        p.setNombre(request.getNombre());
        p.setDescripcion(request.getDescripcion());
        p.setImgUrl(request.getImgUrl());
        p.setIdCategoria(request.getIdCategoria());
        p.setEstado(1);
        producto savedProducto = productoRep.save(p);

        // 3. Asociar gramajes si los envía
        if (request.getIdGramajes() != null) {
            asociarGramajes(savedProducto.getIdProducto(), request.getIdGramajes());
        }

        return enriquecerProducto(savedProducto);
    }

    // ─── Actualización ─────────────────────────────────────────────────────

    @Transactional
    public ProductoDto actualizarProductoConGramajes(Long id, ProductoRequestDto request) {
        producto p = productoRep.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));

        p.setNombre(request.getNombre());
        p.setDescripcion(request.getDescripcion());
        p.setImgUrl(request.getImgUrl());
        p.setIdCategoria(request.getIdCategoria());
        productoRep.save(p);

        // Reemplazar gramajes si se envían
        if (request.getIdGramajes() != null) {
            gramajeProductoRep.deleteByIdProducto(id);
            asociarGramajes(id, request.getIdGramajes());
        }

        return enriquecerProducto(p);
    }

    // ─── Estado ────────────────────────────────────────────────────────────

    public void cambiarEstadoProducto(Long id, int estado) {
        producto p = productoRep.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
        p.setEstado(estado);
        productoRep.save(p);
    }

    // ─── Relación Producto-Gramaje ──────────────────────────────────────────

    public void asociarGramajeAProducto(Long idProducto, Long idGramaje) {
        if (gramajeProductoRep.existsByIdProductoAndIdGramaje(idProducto, idGramaje)) {
            throw new RuntimeException("Esta relación producto-gramaje ya existe");
        }
        gramaje_producto rel = new gramaje_producto();
        rel.setIdProducto(idProducto);
        rel.setIdGramaje(idGramaje);
        gramajeProductoRep.save(rel);
    }

    public void eliminarAsociacionGramajeProducto(Long idProducto, Long idGramaje) {
        gramajeProductoRep.findByIdProducto(idProducto).stream()
                .filter(r -> r.getIdGramaje().equals(idGramaje))
                .findFirst()
                .ifPresent(r -> gramajeProductoRep.deleteById(r.getIdGramajeProducto()));
    }

    public List<GramajeDto> listarGramajesPorProducto(Long idProducto) {
        return gramajeProductoRep.findByIdProducto(idProducto).stream()
                .map(rel -> gramajeAtomicService.obtenerEntidadPorId(rel.getIdGramaje())
                        .map(gramajeAtomicService::toDto)
                        .orElse(null))
                .filter(g -> g != null)
                .collect(Collectors.toList());
    }

    // ─── Helpers internos ──────────────────────────────────────────────────

    private void asociarGramajes(Long idProducto, List<Long> idGramajes) {
        for (Long idGramaje : idGramajes) {
            if (!gramajeProductoRep.existsByIdProductoAndIdGramaje(idProducto, idGramaje)) {
                gramaje_producto rel = new gramaje_producto();
                rel.setIdProducto(idProducto);
                rel.setIdGramaje(idGramaje);
                gramajeProductoRep.save(rel);
            }
        }
    }

    private ProductoDto enriquecerProducto(producto p) {
        ProductoDto dto = new ProductoDto();
        dto.setIdProducto(p.getIdProducto());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        dto.setImgUrl(p.getImgUrl());
        dto.setEstado(p.getEstado());
        dto.setIdCategoria(p.getIdCategoria());

        // Enriquecer nombre de categoría
        categoriaRep.findById((long) p.getIdCategoria())
                .ifPresent(cat -> dto.setNombreCategoria(cat.getNombre()));

        // Enriquecer gramajes asociados
        dto.setGramajes(listarGramajesPorProducto(p.getIdProducto()));

        return dto;
    }
}
