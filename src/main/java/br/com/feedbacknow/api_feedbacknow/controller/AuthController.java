package br.com.feedbacknow.api_feedbacknow.controller;

import br.com.feedbacknow.api_feedbacknow.dto.LoginRequest;
import br.com.feedbacknow.api_feedbacknow.util.JwUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwUtil jwtUtil;

    public AuthController(JwUtil jwtUtil){
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        if (!"admin".equals(request.username()) || !"123456".equals(request.password())){

            return ResponseEntity
                    .status(401)
                    .body(Map.of("erro", "Usuario ou senha invalidos"));
        }

        // gera  o jwt
        String token = jwtUtil.gerarToken("ADMIN");

        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "tipo", "Bearer"
                )
        );

    }


}
