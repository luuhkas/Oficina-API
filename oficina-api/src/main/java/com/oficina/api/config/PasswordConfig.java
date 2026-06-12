package com.oficina.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Bean global de PasswordEncoder (BCrypt 10 rounds).
 * Usado para hash de senhas em cadastro/atualizacao de usuarios e
 * para verificacao na rotina de login (Fase 4).
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
