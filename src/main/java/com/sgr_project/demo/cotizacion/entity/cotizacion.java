package com.sgr_project.demo.cotizacion.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "cotizacion")
public class cotizacion {
    
    @Id
    @Column(name = "id_cotizacion")
    private String id; // El trigger genera 'CO001', etc.

    @Column(name = "id_cliente")
    private Long idCliente;

    @Column(name = "id_vendedor")
    private Long idVendedor;

    @Column(name = "fecha_emision")
    private LocalDateTime fechaEmision;

    @Column(name = "dias_credito")
    private int diasCredito;

    private double subtotal;

    @Column(name = "total_gastos")
    private double totalGastos;

    @Column(name = "total_final")
    private double totalFinal;

    private int estado; // 1: Pendiente, 2: Aprobada, etc.

    private String observacion;

    @Lob
    @Column(name = "pdf_archivo", columnDefinition = "LONGBLOB")
    private byte[] pdfArchivo;
}
