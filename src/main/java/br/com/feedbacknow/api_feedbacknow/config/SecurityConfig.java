package br.com.feedbacknow.api_feedbacknow.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 🔴 Retorno JSON padronizado para erro 401
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(
                    "{\"erro\": \"Não autorizado\", \"detalhe\": \"Credenciais inválidas ou ausentes.\"}"
            );
        };
    }

    // 🌍 CORS GLOBAL — compatível com React, ngrok e Meta
    @Bean
    public CorsFilter corsFilter() {

        CorsConfiguration config = new CorsConfiguration();

        // 🔑 necessário para cookies, auth headers, etc.
        config.setAllowCredentials(true);

        // ✅ ESSENCIAL: usar patterns (NUNCA allowedOrigins("*"))
        config.setAllowedOriginPatterns(List.of("*"));

        // Métodos permitidos
        config.addAllowedMethod("*");

        // Headers permitidos
        config.addAllowedHeader("*");

        // Cache do preflight
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }

    // 🔐 CONFIGURAÇÃO PRINCIPAL DE SEGURANÇA
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // ✅ Ativa o CORS global acima
                .cors(Customizer.withDefaults())

                // 🔓 CSRF desativado (API REST)
                .csrf(csrf -> csrf.disable())

                // 🔐 API sem sessão
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 🔐 HTTP Basic (ambiente de dev/teste)
                .httpBasic(Customizer.withDefaults())

                // 🔴 Resposta JSON para 401
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint(authenticationEntryPoint())
                )

                // 🔐 CONTROLE DE ROTAS
                .authorizeHttpRequests(auth -> auth

                        // Preflight CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 🔓 ROTAS PÚBLICAS
                        .requestMatchers(
                                "/health",
                                "/webhook/**",
                                "/sentiment/**",
                                "/sentiments/**",
                                "/batch/**",
                                "/estado/**",
                                "/feedbacks/**",
                                "/notifications/alerts",
                                // --- CORREÇÕES PARA O SWAGGER ABAIXO ---
                                "/v3/api-docs/**",         // Caminho dos arquivos JSON/YAML da API
                                "/swagger-ui/**",          // Recursos da interface (JS, CSS, etc)
                                "/swagger-ui.html",        // Página principal do Swagger UI
                                "/swagger-resources/**",   // Recursos adicionais (opcional)
                                "/webjars/**"              // Bibliotecas estáticas do Swagger

                        ).permitAll()

                        // 🔒 Demais rotas exigem autenticação
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    // 🔐 Usuário em memória (apenas DEV)
    @Bean
    public UserDetailsService userDetailsService() {

        UserDetails admin = User
                .withUsername("admin")
                .password("{noop}123456")
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }
}