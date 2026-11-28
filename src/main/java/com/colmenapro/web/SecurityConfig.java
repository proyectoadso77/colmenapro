package com.colmenapro.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.colmenapro.service.UsuarioDetailsService;

/**
 * Configuración de Spring Security: cómo se inicia sesión, cómo se guardan las
 * contraseñas y qué rutas puede ver cada perfil.
 *
 * Rutas públicas: /, /precios, /login, /registro (GET y POST, con CSRF), /registro/disponible, /js/**, /origen/** (página del QR), /css/**, /img/** y /error/**.
 * Solo ADMIN: crear, editar y eliminar apiarios, y todo /usuarios/**. El resto pide sesión.
 * El permiso por apiario (el apicultor solo ve lo suyo) lo revisa además {@link com.colmenapro.service.Acceso}.
 *
 * Patrón Chain of Responsibility: cada petición pasa por la cadena de filtros de
 * Spring Security (SecurityFilterChain); cada filtro hace su parte (sesión, CSRF,
 * login, permisos) y pasa la petición al siguiente.
 */
@Configuration
public class SecurityConfig {

    /**
     * Codificador de contraseñas. BCrypt crea hashes seguros y cada hash lleva su propio "salt".
     * Es un bean Singleton: Spring crea uno solo y lo comparte (lo usan el login y UsuarioService).
     *
     * @return el codificador BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Proveedor de autenticación: hace que Spring Security busque los usuarios en la
     * base de datos (con {@link UsuarioDetailsService}) y compare la contraseña con BCrypt.
     *
     * @param usuarioDetailsService servicio que carga el usuario por su nombre
     * @return el proveedor configurado
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(UsuarioDetailsService usuarioDetailsService) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(usuarioDetailsService);
        proveedor.setPasswordEncoder(passwordEncoder());
        // Por defecto Spring revisa si la cuenta está desactivada ANTES de la contraseña: así,
        // con cualquier clave, se sabría qué usuarios existen y están desactivados. Aquí se
        // revisa DESPUÉS: el aviso "cuenta desactivada" solo sale si la contraseña es correcta.
        // (ColmenaPro no usa cuentas bloqueadas ni vencidas, solo activo / inactivo.)
        proveedor.setPreAuthenticationChecks(usuario -> { });
        proveedor.setPostAuthenticationChecks(usuario -> {
            if (!usuario.isEnabled()) {
                throw new DisabledException("La cuenta está desactivada.");
            }
        });
        return proveedor;
    }

    /**
     * Cadena de filtros de seguridad: reglas de acceso por ruta, página de login,
     * manejo de cuenta desactivada (/login?desactivado) y cierre de sesión.
     *
     * @param http                   constructor de la configuración de seguridad
     * @param authenticationProvider proveedor que valida usuario y contraseña
     * @return la cadena de filtros que Spring aplica a cada petición
     * @throws Exception si la configuración no se puede construir
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, DaoAuthenticationProvider authenticationProvider)
            throws Exception {

        http
            .authenticationProvider(authenticationProvider)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/registro", "/registro/disponible", "/precios","/css/**", "/js/**", "/img/**", "/origen/**", "/error/**").permitAll()
                .requestMatchers("/apiarios/nuevo", "/apiarios/editar/**", "/apiarios/guardar",
                        "/apiarios/eliminar/**").hasRole("ADMIN")
                .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/panel", true)
                // Si la cuenta está desactivada (activo = false) Spring lanza DisabledException:
                // se envía a /login?desactivado para mostrar un mensaje distinto al de clave incorrecta.
                .failureHandler((request, response, error) -> response.sendRedirect(request.getContextPath()
                        + (error instanceof DisabledException ? "/login?desactivado" : "/login?error")))
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}
