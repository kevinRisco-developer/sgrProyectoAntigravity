package com.sgr_project.demo.producto.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;

@Entity
@Table(name = "gramaje_producto")
public class gramaje_producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @jakarta.persistence.Column(name = "id_gramaje_producto")
    private Long idGramajeProducto;

    @jakarta.persistence.Column(name = "id_producto")
    private Long idProducto;

    @jakarta.persistence.Column(name = "id_gramaje")
    private Long idGramaje;

    public Long getIdGramajeProducto() {
        return idGramajeProducto;
    }

    public void setIdGramajeProducto(Long idGramajeProducto) {
        this.idGramajeProducto = idGramajeProducto;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public Long getIdGramaje() {
        return idGramaje;
    }

    public void setIdGramaje(Long idGramaje) {
        this.idGramaje = idGramaje;
    }

}
