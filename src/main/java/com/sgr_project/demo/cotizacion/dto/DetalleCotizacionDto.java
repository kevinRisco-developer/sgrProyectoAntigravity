package com.sgr_project.demo.cotizacion.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DetalleCotizacionDto {
    private Long id;
    private Long idProducto;
    private Long idGramaje;
    private Long idTipoUnidad;
    private Integer cantidad;
    private String descripcion;
    private Double precioUnitario; // entered by the seller
    private Double total;          // entered by the seller; trigger calculates subtotal & igv
    // Descriptive fields for PDF view
    private String nombreProducto;
    private String tipoUnidad;
    private Double igv;
    private Double subtotal;
}
