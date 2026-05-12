package com.sgr_project.demo.cotizacion.dto;

import lombok.Data;

@Data
public class GastoRequestDto {
    private String idCotizacion;
    private String categoria;
    private String descripcion;
    private double monto;
}
