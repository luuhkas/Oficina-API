package com.oficina.api.controller;

import com.oficina.api.dto.LoginRequest;
import com.oficina.api.dto.LoginResponse;
import com.oficina.api.entity.Usuario;
import com.oficina.api.enums.Role;
import com.oficina.api.repository.UsuarioRepository;
import com.oficina.api.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller de autenticacao. Unico endpoint publico (junto com a propria rota /auth/**).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepo;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest req) {
        // O AuthenticationManager delega para o DaoAuthenticationProvider, que:
        //  1. chama UserDetailsServiceImpl.loadUserByUsername(email) -> Usuario do banco
        //  2. compara req.senha() com o hash BCrypt usando o PasswordEncoder
        //  3. lanca BadCredentialsException se nao bater
        var auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.senha()));

        UserDetails usuario = (UserDetails) auth.getPrincipal();
        String token = jwtService.gerarToken(usuario);

        // Releitura para devolver a Role tipada
        Usuario u = usuarioRepo.findByEmail(req.email())
                .orElseThrow(() -> new BadCredentialsException("Credenciais invalidas"));

        return new LoginResponse(token, u.getEmail(), Role.valueOf(u.getRole().name()),
                jwtService.getExpiracaoMs());
    }
}
