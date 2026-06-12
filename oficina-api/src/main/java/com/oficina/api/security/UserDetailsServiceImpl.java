package com.oficina.api.security;

import com.oficina.api.entity.Usuario;
import com.oficina.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementacao do UserDetailsService do Spring Security.
 * O Spring chama esse servico durante o login para carregar o usuario
 * pelo "username" (no nosso caso, o email).
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository repo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado: " + email));

        // Prefixo 'ROLE_' eh convencao do Spring Security para casar com hasRole(...)
        var authority = new SimpleGrantedAuthority("ROLE_" + u.getRole().name());

        return new User(
                u.getEmail(),
                u.getSenhaHash(),
                u.getAtivo(),                   // enabled
                true,                            // accountNonExpired
                true,                            // credentialsNonExpired
                true,                            // accountNonLocked
                List.of(authority)
        );
    }
}
