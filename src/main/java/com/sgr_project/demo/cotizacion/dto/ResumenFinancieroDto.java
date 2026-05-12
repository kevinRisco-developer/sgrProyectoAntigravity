package com.sgr_project.demo.cotizacion.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResumenFinancieroDto {
    private String idCotizacion;
    private double totalIngresos; // totalFinal
    private double totalGastos;
    private double utilidad;      // ganancia o pérdida
    private double porcentajeUtilidad;
}
