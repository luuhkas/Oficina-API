package com.oficina.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Servico responsavel por gerar e validar tokens JWT.
 * Usa a biblioteca jjwt 0.12.x (API "moderna" sem 'parserBuilder').
 * A chave secreta vem de jwt.secret no application.properties.
 */
@Service
public class JwtService {

    private final SecretKey chave;
    private final long expiracaoMs;

    public JwtService(@Value("${jwt.secret}") String segredo,
                      @Value("${jwt.expiration-ms}") long expiracaoMs) {
        // Usa os bytes UTF-8 do segredo. Tem que ter pelo menos 32 chars (256 bits) para HS256.
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMs = expiracaoMs;
    }

    /** Gera um token JWT contendo o email do usuario no 'subject' e a role como claim. */
    public String gerarToken(UserDetails usuario) {
        Map<String, Object> claims = new HashMap<>();
        usuario.getAuthorities().stream().findFirst()
                .ifPresent(a -> claims.put("role", a.getAuthority()));

        Date agora = new Date();
        Date expira = new Date(agora.getTime() + expiracaoMs);

        return Jwts.builder()
                .claims(claims)
                .subject(usuario.getUsername())
                .issuedAt(agora)
                .expiration(expira)
                .signWith(chave)
                .compact();
    }

    /** Extrai o email (subject) do token. */
    public String extrairEmail(String token) {
        return extrair(token, Claims::getSubject);
    }

    /** Valida assinatura + expiracao + se o email do token bate com o UserDetails. */
    public boolean tokenValido(String token, UserDetails usuario) {
        try {
            String email = extrairEmail(token);
            return email.equals(usuario.getUsername()) && !expirado(token);
        } catch (Exception ex) {
            return false;
        }
    }

    public long getExpiracaoMs() {
        return expiracaoMs;
    }

    // -------- helpers internos --------

    private <T> T extrair(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }

    private boolean expirado(String token) {
        return extrair(token, Claims::getExpiration).before(new Date());
    }
}
