package br.com.feedbacknow.api_feedbacknow.infra.security;


import br.com.feedbacknow.api_feedbacknow.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component

public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    TokenService tokenService;

    @Autowired
    UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();

        // ROTAS QUE NÃO PRECISAM DE TOKEN JWT
        if (requestURI.startsWith("/auth/") ||
                requestURI.equals("/health") ||
                requestURI.startsWith("/webhook/") ||
                requestURI.startsWith("/swagger-ui/") ||
                requestURI.startsWith("/v3/api-docs/")) {

            // PERMITE A REQUISIÇÃO SEM VALIDAR TOKEN
            filterChain.doFilter(request, response);
            return; // ⬅️ IMPORTANTE: SAIR DO MÉTODO AQUI!
        }
        // ⬆️ ⬆️ ⬆️ FIM DO NOVO CÓDIGO ⬆️ ⬆️ ⬆️

        // AGORA VALIDA TOKEN PARA ROTAS PROTEGIDAS
        var token = this.recoverToken(request);

        if (token != null) {
            var username = tokenService.validateToken(token);

            if (username != null && !username.isEmpty()) {
                Optional<UserDetails> user = Optional.ofNullable(userRepository.findByUsername(username));

                if (user.isPresent()) {
                    var authentication = new UsernamePasswordAuthenticationToken(
                            user.get(),
                            null,
                            user.get().getAuthorities()
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader == null) return null;
        return authHeader.replace("Bearer ", "");
    }
}
