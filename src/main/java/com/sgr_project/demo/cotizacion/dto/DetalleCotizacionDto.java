package com.sgr_project.demo.cotizacion.dto;

import lombok.Data;

@Data
public class DetalleCotizacionDto {
    private Integer id;
    private Integer idProducto;
    private Integer idTipoUnidad;
    private Integer cantidad;
    private String descripcion;
    private Double subtotal;
    // Campos descriptivos para la vista
    private String nombreProducto;
    private String tipoUnidad;
}
