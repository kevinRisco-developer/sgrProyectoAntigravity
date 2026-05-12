package com.sgr_project.demo.producto.dto;

import java.util.List;

/**
 * DTO de entrada para crear/actualizar un producto con sus gramajes en un solo request.
 */
public class ProductoRequestDto {
    private String nombre;
    private String descripcion;
    private String imgUrl;
    private Integer idCategoria;
    private List<Long> idGramajes;  // IDs de gramajes a asociar

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public List<Long> getIdGramajes() { return idGramajes; }
    public void setIdGramajes(List<Long> idGramajes) { this.idGramajes = idGramajes; }
}
