package com.sgr_project.demo.gasto.entity;

import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "gasto_detalle")
public class gasto_detalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(name = "id_gasto")
    private Long idGasto;

    @Column(name = "id_detalle")
    private Long idDetalle;

    private String descripcion;
    private String observacion;
    private Double costo;

    @Column(name = "estado_pago")
    private String estadoPago;

    @Column(name = "fecha_pago")
    private Timestamp fechaPago;

    public Long getId_gasto() {
        return idGasto;
    }

    public void setId_gasto(Long id_gasto) {
        this.idGasto = id_gasto;
    }

    public Long getId_detalle() {
        return idDetalle;
    }

    public void setId_detalle(Long id_detalle) {
        this.idDetalle = id_detalle;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Double getCosto() {
        return costo;
    }

    public void setCosto(Double costo) {
        this.costo = costo;
    }

    public String getEstado_pago() {
        return estadoPago;
    }

    public void setEstado_pago(String estado_pago) {
        this.estadoPago = estado_pago;
    }

    public Timestamp getFecha_pago() {
        return fechaPago;
    }

    public void setFecha_pago(Timestamp fecha_pago) {
        this.fechaPago = fecha_pago;
    }

}
