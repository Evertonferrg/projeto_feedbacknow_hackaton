package br.com.feedbacknow.api_feedbacknow.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/teste")
    @PreAuthorize("hasRole('ADMIN')")
    public String teste() {

        return "Acesso liberado";
    }
}
