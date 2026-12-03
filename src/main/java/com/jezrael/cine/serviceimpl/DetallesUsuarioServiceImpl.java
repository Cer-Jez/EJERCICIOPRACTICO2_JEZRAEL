package com.jezrael.cine.serviceimpl;

import com.jezrael.cine.domain.Usuario;
import com.jezrael.cine.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carga las credenciales desde MySQL. Una cuenta con activo=false queda "disabled" y no puede autenticarse. */
@Service
public class DetallesUsuarioServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepo;

    public DetallesUsuarioServiceImpl(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = usuarioRepo.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
        return User.withUsername(u.getEmail())
                .password(u.getPassword())
                .roles(u.getRol().getNombre())
                .disabled(!u.isActivo())
                .build();
    }
}
