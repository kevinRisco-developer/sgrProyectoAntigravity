package com.sgr_project.demo.producto.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "gramaje")
public class gramaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @jakarta.persistence.Column(name = "id_gramaje")
    private Long idGramaje;

    @jakarta.persistence.Column(name = "descripcion")
    private String descripcion;

    public Long getIdGramaje() {
        return idGramaje;
    }

    public void setIdGramaje(Long idGramaje) {
        this.idGramaje = idGramaje;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

}
