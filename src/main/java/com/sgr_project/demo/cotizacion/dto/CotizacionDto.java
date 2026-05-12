package com.sgr_project.demo.cotizacion.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CotizacionDto {
    private String id;
    private Long idCliente;
    private Long idVendedor;
    private LocalDateTime fechaEmision;
    private int diasCredito;
    private double subtotal;
    private double totalGastos;
    private double totalFinal;
    private int estado;
    private String observacion;
    private List<DetalleCotizacionDto> detalles;
}
