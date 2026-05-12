package com.sgr_project.demo.producto.dto;

import java.util.List;

public class ProductoDto {
    private Long idProducto;
    private String nombre;
    private String descripcion;
    private String imgUrl;
    private Integer estado;
    private Integer idCategoria;
    private String nombreCategoria;
    private List<GramajeDto> gramajes;

    public ProductoDto() {}

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }
    public Integer getEstado() { return estado; }
    public void setEstado(Integer estado) { this.estado = estado; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }
    public List<GramajeDto> getGramajes() { return gramajes; }
    public void setGramajes(List<GramajeDto> gramajes) { this.gramajes = gramajes; }
}
