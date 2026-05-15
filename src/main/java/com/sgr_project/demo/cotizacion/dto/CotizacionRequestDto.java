package com.sgr_project.demo.cotizacion.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CotizacionRequestDto {
    private Long idCliente;
    private Long idVendedor;
    private int diasCredito;
    private String observacion;
}
