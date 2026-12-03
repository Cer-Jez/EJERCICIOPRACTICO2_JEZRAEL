package com.jezrael.cine.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PeliculaForm {

    private Long id;

    @NotBlank(message = "Ingrese el título")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String titulo;

    @NotBlank(message = "Ingrese el género")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String genero;

    @NotNull(message = "Ingrese la duración")
    @Min(value = 1, message = "Debe ser mayor que cero")
    @Max(value = 65535, message = "Máximo 65535 minutos")
    private Integer duracionMin;

    @NotBlank(message = "Ingrese la sinopsis")
    @Size(max = 1000, message = "Máximo 1000 caracteres")
    private String sinopsis;

    private boolean activa = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public Integer getDuracionMin() { return duracionMin; }
    public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }
    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
