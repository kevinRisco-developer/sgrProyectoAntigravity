package com.sgr_project.demo.common.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.LocalDateTime;

@Entity
@Table(name = "peru_api_cache")
public class PeruApiCache {

    @Id
    @Column(name = "documento", length = 15)
    private String documento;

    @Column(nullable = false)
    private String nombre;

    private String apellido;

    @Column(name = "tipo_documento", length = 10)
    private String tipoDocumento; // DNI o RUC

    @Column(name = "fecha_consulta")
    private LocalDateTime fechaConsulta;

    public PeruApiCache() {}

    public PeruApiCache(String documento, String nombre, String apellido, String tipoDocumento) {
        this.documento = documento;
        this.nombre = nombre;
        this.apellido = apellido;
        this.tipoDocumento = tipoDocumento;
        this.fechaConsulta = LocalDateTime.now();
    }

    // Getters and Setters
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public LocalDateTime getFechaConsulta() { return fechaConsulta; }
    public void setFechaConsulta(LocalDateTime fechaConsulta) { this.fechaConsulta = fechaConsulta; }
}
