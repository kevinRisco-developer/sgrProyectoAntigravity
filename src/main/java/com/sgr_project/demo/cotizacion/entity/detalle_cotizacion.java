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
    private Integer id;

    @Column(name = "id_cotizacion")
    private String idCotizacion;

    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "id_tipoUnidad")
    private Integer idTipoUnidad;

    private Integer cantidad;

    private String descripcion;

    @Column(name = "subtotal")
    private Double subtotal;

    @Column(name = "precio_unitario")
    private Double precioUnitario;
}
