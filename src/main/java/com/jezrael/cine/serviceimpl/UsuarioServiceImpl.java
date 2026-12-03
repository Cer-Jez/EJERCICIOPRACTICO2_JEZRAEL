package com.jezrael.cine.serviceimpl;

import com.jezrael.cine.domain.Rol;
import com.jezrael.cine.domain.Usuario;
import com.jezrael.cine.dto.RegistroForm;
import com.jezrael.cine.dto.UsuarioForm;
import com.jezrael.cine.exception.RecursoNoEncontradoException;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.repository.RolRepository;
import com.jezrael.cine.repository.UsuarioRepository;
import com.jezrael.cine.service.UsuarioService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final int LONGITUD_MINIMA_CLAVE = 8;

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder codificador;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepo, RolRepository rolRepo, PasswordEncoder codificador) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.codificador = codificador;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepo.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioForm formularioDe(Long id) {
        Usuario u = obtener(id);
        UsuarioForm form = new UsuarioForm();
        form.setId(u.getId());
        form.setNombre(u.getNombre());
        form.setEmail(u.getEmail());
        form.setRolId(u.getRol().getId());
        form.setActivo(u.isActivo());
        return form;
    }

    @Override
    @Transactional
    public Usuario registrar(RegistroForm form) {
        if (!form.getPassword().equals(form.getConfirmacion())) {
            throw new ReglaNegocioException("confirmacion", "Las contraseñas no coinciden");
        }
        String email = normalizar(form.getEmail());
        verificarCorreoLibre(email, null);
        Rol rolUsuario = rolRepo.findByNombre(Rol.USUARIO)
                .orElseThrow(() -> new IllegalStateException("Falta el rol USUARIO en la base de datos"));
        Usuario u = new Usuario();
        u.setNombre(form.getNombre().trim());
        u.setEmail(email);
        u.setPassword(codificador.encode(form.getPassword()));
        u.setRol(rolUsuario);
        u.setActivo(true);
        return guardarControlandoDuplicado(u);
    }

    @Override
    @Transactional
    public Usuario crear(UsuarioForm form) {
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new ReglaNegocioException("password", "La contraseña es obligatoria");
        }
        validarLongitudClave(form.getPassword());
        String email = normalizar(form.getEmail());
        verificarCorreoLibre(email, null);
        Usuario u = new Usuario();
        u.setNombre(form.getNombre().trim());
        u.setEmail(email);
        u.setPassword(codificador.encode(form.getPassword()));
        u.setRol(buscarRol(form.getRolId()));
        u.setActivo(form.isActivo());
        return guardarControlandoDuplicado(u);
    }

    @Override
    @Transactional
    public Usuario actualizar(UsuarioForm form, String emailAdminActual) {
        Usuario u = obtener(form.getId());
        String email = normalizar(form.getEmail());
        verificarCorreoLibre(email, u.getId());
        Rol nuevoRol = buscarRol(form.getRolId());
        if (esCuentaPropia(u, emailAdminActual)
                && (!form.isActivo() || !Rol.ADMIN.equals(nuevoRol.getNombre()))) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta ni quitarse el rol ADMIN");
        }
        u.setNombre(form.getNombre().trim());
        u.setEmail(email);
        u.setRol(nuevoRol);
        u.setActivo(form.isActivo());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validarLongitudClave(form.getPassword());
            u.setPassword(codificador.encode(form.getPassword()));
        }
        return guardarControlandoDuplicado(u);
    }

    @Override
    @Transactional
    public Usuario cambiarEstado(Long id, boolean activo, String emailAdminActual) {
        Usuario u = obtener(id);
        if (!activo && esCuentaPropia(u, emailAdminActual)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta");
        }
        u.setActivo(activo);
        return u;
    }

    private boolean esCuentaPropia(Usuario u, String emailActual) {
        return emailActual != null && u.getEmail().equalsIgnoreCase(emailActual);
    }

    private Rol buscarRol(Long rolId) {
        return rolRepo.findById(rolId).orElseThrow(() -> new ReglaNegocioException("rolId", "Rol inválido"));
    }

    private void validarLongitudClave(String clave) {
        if (clave.length() < LONGITUD_MINIMA_CLAVE) {
            throw new ReglaNegocioException("password", "Debe tener al menos 8 caracteres");
        }
    }

    private void verificarCorreoLibre(String email, Long idPropio) {
        boolean ocupado = idPropio == null
                ? usuarioRepo.existsByEmailIgnoreCase(email)
                : usuarioRepo.existsByEmailIgnoreCaseAndIdNot(email, idPropio);
        if (ocupado) {
            throw new ReglaNegocioException("email", "Ese correo ya está registrado");
        }
    }

    private Usuario guardarControlandoDuplicado(Usuario u) {
        try {
            return usuarioRepo.saveAndFlush(u);
        } catch (DataIntegrityViolationException e) {
            // Carrera entre dos registros con el mismo correo: la restricción UNIQUE de MySQL decide.
            throw new ReglaNegocioException("email", "Ese correo ya está registrado");
        }
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
