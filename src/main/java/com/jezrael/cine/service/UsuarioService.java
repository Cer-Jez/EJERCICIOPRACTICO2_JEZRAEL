package com.jezrael.cine.service;

import com.jezrael.cine.domain.Rol;
import com.jezrael.cine.domain.Usuario;
import com.jezrael.cine.dto.RegistroForm;
import com.jezrael.cine.dto.UsuarioForm;

import java.util.List;

public interface UsuarioService {

    List<Usuario> listar();

    Usuario obtener(Long id);

    List<Rol> listarRoles();

    UsuarioForm formularioDe(Long id);

    /** Registro público: siempre crea una cuenta con rol USUARIO. */
    Usuario registrar(RegistroForm form);

    Usuario crear(UsuarioForm form);

    Usuario actualizar(UsuarioForm form, String emailAdminActual);

    /** Activa o desactiva una cuenta (no se borran usuarios: se conserva el historial). */
    Usuario cambiarEstado(Long id, boolean activo, String emailAdminActual);
}
