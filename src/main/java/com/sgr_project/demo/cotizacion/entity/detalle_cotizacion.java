package com.sgr_project.demo.cotizacion.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "detalle_cotizacion")
public class detalle_cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long id;

    @Column(name = "id_cotizacion")
    private String idCotizacion;

    @Column(name = "id_producto")
    private Long idProducto;

    @Column(name = "id_gramaje")
    private Long idGramaje;

    @Column(name = "id_tipoUnidad")
    private Long idTipoUnidad;

    private Integer cantidad;

    private String descripcion;

    @Column(name = "precio_unitario")
    private Double precioUnitario;

    // Calculated by trigger trg_calcular_detalle_cotizacion based on total &
    // cantidad
    private Double subtotal;

    private Double igv;

    // The value the user enters; trigger derives subtotal and igv from this
    private Double total;
}
