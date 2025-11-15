package com.projetopoow.infra.security;

import com.projetopoow.exception.AcessoNegadoException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    private final AcessoNegadoException acessoNegadoHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(acessoNegadoHandler)
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/usuarios/registrar").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/eventos/publicos").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/eventos/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/eventos/meus-eventos").hasAuthority("ORGANIZADOR")
                        .requestMatchers(HttpMethod.POST, "/api/eventos").hasAuthority("ORGANIZADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/eventos/*").hasAuthority("ORGANIZADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/eventos/*").hasAuthority("ORGANIZADOR")
                        .requestMatchers(HttpMethod.POST, "/api/eventos/*/cancelar").hasAuthority("ORGANIZADOR")
                        .requestMatchers(HttpMethod.GET, "/api/eventos/*/participantes").hasAuthority("ORGANIZADOR")
                        .requestMatchers("/api/eventos/*/inscrever").hasAuthority("PARTICIPANTE")
                        .requestMatchers("/api/eventos/*/cancelar-inscricao").hasAuthority("PARTICIPANTE")
                        .requestMatchers("/api/minhas-inscricoes").hasAuthority("PARTICIPANTE")
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/meu-perfil").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/usuarios/meu-perfil").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/usuarios/meu-perfil/senha").authenticated()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
