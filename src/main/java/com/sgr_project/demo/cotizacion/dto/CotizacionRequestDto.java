package com.sgr_project.demo.cotizacion.dto;

import lombok.Data;

@Data
public class CotizacionRequestDto {
    private Long idCliente;
    private Long idVendedor;
    private int diasCredito;
    private double subtotal;
    private double totalGastos;
    private double totalFinal;
    private String observacion;
}
