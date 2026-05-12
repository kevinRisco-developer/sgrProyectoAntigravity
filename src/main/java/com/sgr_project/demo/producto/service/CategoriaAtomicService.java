package com.sgr_project.demo.producto.service;

import com.sgr_project.demo.producto.dto.CategoriaDto;
import com.sgr_project.demo.producto.entity.categoria;
import com.sgr_project.demo.producto.repository.categoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * SERVICIO ATÓMICO — Operaciones simples de CRUD sobre Categoría.
 * No contiene lógica de negocio compuesta.
 */
@Service
public class CategoriaAtomicService {

    @Autowired
    private categoriaRepository categoriaRep;

    public List<CategoriaDto> listarCategorias() {
        return categoriaRep.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<CategoriaDto> listarCategoriasActivas() {
        return categoriaRep.findByEstado(1).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<CategoriaDto> obtenerCategoriaPorId(Long id) {
        return categoriaRep.findById(id).map(this::toDto);
    }

    public CategoriaDto crearCategoria(CategoriaDto dto) {
        if (categoriaRep.existsByNombre(dto.getNombre())) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + dto.getNombre());
        }
        categoria entity = new categoria();
        entity.setNombre(dto.getNombre());
        entity.setEstado(1);
        return toDto(categoriaRep.save(entity));
    }

    public CategoriaDto actualizarCategoria(Long id, CategoriaDto dto) {
        categoria entity = categoriaRep.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
        entity.setNombre(dto.getNombre());
        return toDto(categoriaRep.save(entity));
    }

    public void cambiarEstadoCategoria(Long id, int estado) {
        categoria entity = categoriaRep.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
        entity.setEstado(estado);
        categoriaRep.save(entity);
    }

    private CategoriaDto toDto(categoria c) {
        return new CategoriaDto(c.getIdCategoria(), c.getNombre(), c.getEstado());
    }
}
