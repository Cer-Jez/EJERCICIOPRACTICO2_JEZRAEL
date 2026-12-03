package com.jezrael.cine.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Formulario de administración. En edición la contraseña es opcional (vacía = no cambia). */
public class UsuarioForm {

    private Long id;

    @NotBlank(message = "Ingrese el nombre")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "Ingrese el correo")
    @Email(message = "Correo con formato inválido")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String email;

    @Size(max = 72, message = "Máximo 72 caracteres")
    private String password;

    @NotNull(message = "Seleccione un rol")
    private Long rolId;

    private boolean activo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Long getRolId() { return rolId; }
    public void setRolId(Long rolId) { this.rolId = rolId; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
