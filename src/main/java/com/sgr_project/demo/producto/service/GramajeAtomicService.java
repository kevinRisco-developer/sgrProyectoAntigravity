package com.sgr_project.demo.producto.service;

import com.sgr_project.demo.producto.dto.GramajeDto;
import com.sgr_project.demo.producto.entity.gramaje;
import com.sgr_project.demo.producto.repository.gramajeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * SERVICIO ATÓMICO — Operaciones simples de CRUD sobre Gramaje.
 */
@Service
public class GramajeAtomicService {

    @Autowired
    private gramajeRepository gramajeRep;

    public List<GramajeDto> listarGramajes() {
        return gramajeRep.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<GramajeDto> obtenerGramajePorId(Long id) {
        return gramajeRep.findById(id).map(this::toDto);
    }

    public Optional<gramaje> obtenerEntidadPorId(Long id) {
        return gramajeRep.findById(id);
    }

    public GramajeDto crearGramaje(GramajeDto dto) {
        if (gramajeRep.existsByDescripcion(dto.getDescripcion())) {
            throw new RuntimeException("Ya existe un gramaje con la descripción: " + dto.getDescripcion());
        }
        gramaje entity = new gramaje();
        entity.setDescripcion(dto.getDescripcion());
        return toDto(gramajeRep.save(entity));
    }

    public GramajeDto actualizarGramaje(Long id, GramajeDto dto) {
        gramaje entity = gramajeRep.findById(id)
                .orElseThrow(() -> new RuntimeException("Gramaje no encontrado: " + id));
        entity.setDescripcion(dto.getDescripcion());
        return toDto(gramajeRep.save(entity));
    }

    public void eliminarGramaje(Long id) {
        if (!gramajeRep.existsById(id)) {
            throw new RuntimeException("Gramaje no encontrado: " + id);
        }
        gramajeRep.deleteById(id);
    }

    // ─── Mapper interno ────────────────────────────────────────────────────
    public GramajeDto toDto(gramaje g) {
        return new GramajeDto(g.getIdGramaje(), g.getDescripcion());
    }
}
