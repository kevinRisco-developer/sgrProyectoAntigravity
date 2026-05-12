package com.sgr_project.demo.producto.dto;

public class CategoriaDto {
    private Long idCategoria;
    private String nombre;
    private Integer estado;

    public CategoriaDto() {}

    public CategoriaDto(Long idCategoria, String nombre, Integer estado) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.estado = estado;
    }

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getEstado() { return estado; }
    public void setEstado(Integer estado) { this.estado = estado; }
}
