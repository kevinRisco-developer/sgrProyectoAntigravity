package com.sgr_project.demo.cotizacion.service;

import com.sgr_project.demo.cotizacion.dto.CotizacionDto;
import com.sgr_project.demo.cotizacion.dto.CotizacionRequestDto;
import com.sgr_project.demo.cotizacion.entity.cotizacion;
import com.sgr_project.demo.cotizacion.repository.cotizacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CotizacionService {

    @Autowired
    private cotizacionRepository repository;

    public List<CotizacionDto> listarTodas() {
        return repository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public CotizacionDto crear(CotizacionRequestDto dto) {
        cotizacion entity = new cotizacion();
        entity.setIdCliente(dto.getIdCliente());
        entity.setIdVendedor(dto.getIdVendedor());
        entity.setFechaEmision(LocalDateTime.now());
        entity.setDiasCredito(dto.getDiasCredito());
        entity.setSubtotal(dto.getSubtotal());
        entity.setTotalGastos(dto.getTotalGastos());
        entity.setTotalFinal(dto.getTotalFinal());
        entity.setEstado(1); // 1: Pendiente
        entity.setObservacion(dto.getObservacion());
        
        return mapToDto(repository.save(entity));
    }

    public CotizacionDto actualizar(String id, CotizacionRequestDto dto) {
        cotizacion entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        if (entity.getEstado() != 1) {
            throw new RuntimeException("Solo se pueden editar cotizaciones en estado Pendiente");
        }

        entity.setIdCliente(dto.getIdCliente());
        entity.setDiasCredito(dto.getDiasCredito());
        entity.setSubtotal(dto.getSubtotal());
        entity.setTotalGastos(dto.getTotalGastos());
        entity.setTotalFinal(dto.getTotalFinal());
        entity.setObservacion(dto.getObservacion());

        return mapToDto(repository.save(entity));
    }

    public void eliminar(String id) {
        cotizacion entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        if (entity.getEstado() != 1) {
            throw new RuntimeException("Solo se pueden eliminar cotizaciones en estado Pendiente");
        }

        repository.delete(entity);
    }

    private CotizacionDto mapToDto(cotizacion entity) {
        CotizacionDto dto = new CotizacionDto();
        dto.setId(entity.getId());
        dto.setIdCliente(entity.getIdCliente());
        dto.setIdVendedor(entity.getIdVendedor());
        dto.setFechaEmision(entity.getFechaEmision());
        dto.setDiasCredito(entity.getDiasCredito());
        dto.setSubtotal(entity.getSubtotal());
        dto.setTotalGastos(entity.getTotalGastos());
        dto.setTotalFinal(entity.getTotalFinal());
        dto.setEstado(entity.getEstado());
        dto.setObservacion(entity.getObservacion());
        return dto;
    }
}
