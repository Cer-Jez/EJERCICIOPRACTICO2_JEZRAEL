package com.jezrael.cine.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

public class ContactoForm implements Serializable {

    @NotBlank(message = "Ingrese su nombre")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombre;

    @NotBlank(message = "Ingrese su correo")
    @Email(message = "Correo con formato inválido")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String email;

    @NotBlank(message = "Ingrese el asunto")
    @Size(max = 120, message = "Máximo 120 caracteres")
    private String asunto;

    @NotBlank(message = "Escriba su mensaje")
    @Size(min = 10, max = 1000, message = "Entre 10 y 1000 caracteres")
    private String mensaje;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
