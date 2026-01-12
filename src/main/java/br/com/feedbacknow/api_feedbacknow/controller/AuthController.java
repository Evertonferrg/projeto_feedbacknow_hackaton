package br.com.feedbacknow.api_feedbacknow.controller;

import br.com.feedbacknow.api_feedbacknow.domain.Role;
import br.com.feedbacknow.api_feedbacknow.domain.User;
import br.com.feedbacknow.api_feedbacknow.dto.LoginRequest;
import br.com.feedbacknow.api_feedbacknow.dto.LoginResponseDTO;
import br.com.feedbacknow.api_feedbacknow.dto.RegisterRequestDTO;
import br.com.feedbacknow.api_feedbacknow.infra.security.TokenService;
import br.com.feedbacknow.api_feedbacknow.repository.RoleRepository;
import br.com.feedbacknow.api_feedbacknow.repository.UserRepository;
import br.com.feedbacknow.api_feedbacknow.util.JwUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest data) {
        // Cria o token de autenticação que o Spring Security entende
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.username(), data.password());

        // O AuthenticationManager vai chamar o seu CustomUserDetailsService
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // Gera o token JWT usando o principal (o usuário autenticado)
        var token = tokenService.generateToken((User) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequestDTO data) {
        // Verifica se usuário já existe
        User userExistente = userRepository.findByUsername(data.username());

        if (userExistente != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Usuário já existe."));
        }

        // Cria novo usuário
        User newUser = new User();
        newUser.setUsername(data.username());
        newUser.setPassword(passwordEncoder.encode(data.password()));
        newUser.setEnabled(true);

        // Busca ou cria a role USER
        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> {
                    Role newRole = new Role("USER");
                    return roleRepository.save(newRole);
                });

        // Associa a role ao usuário
        newUser.setRoles(Set.of(userRole));

        // Salva o usuário
        userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "mensagem", "Usuário criado com sucesso!",
                        "username", data.username()
                ));
    }
}