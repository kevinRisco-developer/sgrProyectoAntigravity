package com.sgr_project.demo.producto.dto;

public class GramajeDto {
    private Long idGramaje;
    private String descripcion;

    public GramajeDto() {}

    public GramajeDto(Long idGramaje, String descripcion) {
        this.idGramaje = idGramaje;
        this.descripcion = descripcion;
    }

    public Long getIdGramaje() { return idGramaje; }
    public void setIdGramaje(Long idGramaje) { this.idGramaje = idGramaje; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
