package com.jezrael.cine.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FuncionForm {

    private Long id;

    @NotNull(message = "Seleccione una película")
    private Long peliculaId;

    @NotBlank(message = "Ingrese la sala")
    @Size(max = 50, message = "Máximo 50 caracteres")
    private String sala;

    @NotNull(message = "Ingrese fecha y hora")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaHora;

    @NotNull(message = "Ingrese el precio")
    @DecimalMin(value = "0.00", message = "No puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
    private BigDecimal precio;

    @NotNull(message = "Ingrese la capacidad")
    @Min(value = 1, message = "Debe ser mayor que cero")
    @Max(value = 65535, message = "Máximo 65535")
    private Integer capacidad;

    private boolean activa = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPeliculaId() { return peliculaId; }
    public void setPeliculaId(Long peliculaId) { this.peliculaId = peliculaId; }
    public String getSala() { return sala; }
    public void setSala(String sala) { this.sala = sala; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
