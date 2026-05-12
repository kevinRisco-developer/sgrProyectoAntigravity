package com.sgr_project.demo.solicitud.entity;

import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "solicitud_cotizacion_web")
public class solicitud_cotizacion_web {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id_solicitud;
    Long id_cliente;
    Long id_producto;
    Long id_gramaje;
    String unidad;
    int cantidad;
    String descripcion;
    Timestamp fecha;
    String estado;
    int id_vendedor_asignado;

    public Long getId_solicitud() {
        return id_solicitud;
    }

    public void setId_solicitud(Long id_solicitud) {
        this.id_solicitud = id_solicitud;
    }

    public Long getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(Long id_cliente) {
        this.id_cliente = id_cliente;
    }

    public Long getId_producto() {
        return id_producto;
    }

    public void setId_producto(Long id_producto) {
        this.id_producto = id_producto;
    }

    public Long getId_gramaje() {
        return id_gramaje;
    }

    public void setId_gramaje(Long id_gramaje) {
        this.id_gramaje = id_gramaje;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getId_vendedor_asignado() {
        return id_vendedor_asignado;
    }

    public void setId_vendedor_asignado(int id_vendedor_asignado) {
        this.id_vendedor_asignado = id_vendedor_asignado;
    }

}
