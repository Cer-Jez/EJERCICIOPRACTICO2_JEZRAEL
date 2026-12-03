package com.jezrael.cine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** ADMIN va al panel de administración; cualquier otro rol, a la cartelera. */
    @Bean
    public AuthenticationSuccessHandler redireccionPorRol() {
        return (request, response, authentication) -> {
            boolean esAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch("ROLE_ADMIN"::equals);
            response.sendRedirect(request.getContextPath() + (esAdmin ? "/admin" : "/cartelera"));
        };
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http, AuthenticationSuccessHandler exito) throws Exception {
        http
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/", "/cartelera", "/contacto", "/registro", "/login",
                                 "/css/**", "/js/**", "/img/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/reservas/**").hasRole("USUARIO")
                .anyRequest().authenticated())
            .formLogin(login -> login
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(exito)
                // Mensaje único: no revela si la cuenta existe, está desactivada o la clave es incorrecta.
                .failureUrl("/login?error")
                .permitAll())
            .logout(salida -> salida
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"));
        return http.build();
    }
}
