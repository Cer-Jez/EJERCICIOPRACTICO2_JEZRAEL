package com.jezrael.cine.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ReservaForm {

    @NotNull(message = "Función requerida")
    private Long funcionId;

    @NotNull(message = "Indique la cantidad de entradas")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Max(value = 65535, message = "La cantidad máxima por reserva es 65535")
    private Integer cantidad;

    public Long getFuncionId() { return funcionId; }
    public void setFuncionId(Long funcionId) { this.funcionId = funcionId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
