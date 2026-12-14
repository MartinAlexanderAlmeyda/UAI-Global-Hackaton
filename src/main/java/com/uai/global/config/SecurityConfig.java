package com.uai.global.config;

import com.uai.global.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return username -> usuarioRepository.findByEmailIgnoreCase(username)
                .map(u -> User.builder()
                        .username(u.getEmail())
                        .password(u.getPasswordHash())
                        .roles(u.getRol().name())
                        .disabled(!Boolean.TRUE.equals(u.getActivo()))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .requestCache(cache -> cache.disable())
                .sessionManagement(sm -> sm
                        .sessionFixation(sf -> sf.newSession())
                )
                .authorizeHttpRequests(auth -> auth
                        // Rutas publicas web, errores y recursos estaticos (evita redirect 999)
                        .requestMatchers(
                                "/", "/index", "/login", "/registro",
                                "/error", "/error/**", "/favicon.ico", "/.well-known/**",
                                "/convenios/**", "/convocatorias/**", "/destinos/**",
                                "/calculadora/**", "/elegibilidad/**",
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/h2-console/**"
                        ).permitAll()
                        // Endpoints REST publicos y monitoreo basico
                        .requestMatchers("/api/health", "/actuator/health", "/api/chat").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/convenios/**", "/api/convocatorias/**", "/api/destinos/**", "/api/calculadora/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/calculadora/**", "/api/elegibilidad/**").permitAll()
                        // Rutas de administracion critica (M15 + gestion de roles)
                        .requestMatchers("/auditoria/**", "/api/auditoria/**", "/admin/usuarios/**").hasRole("ADMIN")
                        // Panel administrativo y estadisticas institucionales (M12, M13)
                        .requestMatchers("/admin/**", "/api/admin/**", "/estadisticas/**", "/api/estadisticas/**").hasAnyRole("COORDINADOR", "ADMIN")
                        // Validacion de documentos de expediente solo por COORDINADOR o ADMIN (M09)
                        .requestMatchers(HttpMethod.POST, "/expediente/*/validar", "/api/expediente/*/validar").hasAnyRole("COORDINADOR", "ADMIN")
                        // Rutas protegidas para usuarios autenticados (M02, M05, M08, M09, M10)
                        .requestMatchers(
                                "/perfil/**", "/postulaciones/**", "/expediente/**",
                                "/homologacion/**", "/notificaciones/**",
                                "/api/postulaciones/**", "/api/expediente/**",
                                "/api/homologacion/**", "/api/notificaciones/**"
                        ).hasAnyRole("ESTUDIANTE", "COORDINADOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}
