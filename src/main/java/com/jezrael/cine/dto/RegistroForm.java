package com.jezrael.cine.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistroForm {

    @NotBlank(message = "Ingrese su nombre")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "Ingrese su correo")
    @Email(message = "Correo con formato inválido")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String email;

    @NotBlank(message = "Ingrese una contraseña")
    @Size(min = 8, max = 72, message = "Debe tener entre 8 y 72 caracteres")
    private String password;

    @NotBlank(message = "Confirme la contraseña")
    private String confirmacion;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmacion() { return confirmacion; }
    public void setConfirmacion(String confirmacion) { this.confirmacion = confirmacion; }
}
