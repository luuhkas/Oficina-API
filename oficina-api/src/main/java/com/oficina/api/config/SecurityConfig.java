package com.oficina.api.config;

import com.oficina.api.security.JwtAuthenticationFilter;
import com.oficina.api.security.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.nio.charset.StandardCharsets;

/**
 * Configuracao central de seguranca da API.
 *
 * Decisoes:
 * - API stateless: cada request leva seu proprio token JWT, sem sessao no servidor.
 * - CSRF desativado: protecao CSRF eh para apps com cookie de sessao; em APIs com
 *   token Bearer no header, o ataque CSRF nao se aplica.
 * - Endpoints publicos: somente POST /auth/login.
 * - DELETEs e tudo abaixo de /usuarios exigem perfil ADMIN.
 * - O filtro JwtAuthenticationFilter roda antes do UsernamePasswordAuthenticationFilter
 *   para que o token Bearer ja popule o SecurityContext.
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final UserDetailsServiceImpl userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()
                // Tudo dentro de /usuarios eh apenas para ADMIN
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                // DELETE em qualquer recurso eh apenas para ADMIN
                .requestMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")
                // Qualquer outra rota: autenticado (qualquer perfil)
                .anyRequest().authenticated()
            )
            // 401 (sem credenciais) vs 403 (credenciais ok mas sem permissao)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, resp, e) -> escreverErro(resp,
                        HttpServletResponse.SC_UNAUTHORIZED, "Token ausente ou invalido"))
                .accessDeniedHandler((req, resp, e) -> escreverErro(resp,
                        HttpServletResponse.SC_FORBIDDEN, "Acesso negado: perfil insuficiente"))
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        var provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    private static void escreverErro(HttpServletResponse resp, int status, String mensagem) throws java.io.IOException {
        resp.setStatus(status);
        resp.setContentType(MediaType.APPLICATION_JSON_VALUE);
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.getWriter().write(
            "{\"status\":" + status + ",\"detail\":\"" + mensagem + "\"}"
        );
    }
}
