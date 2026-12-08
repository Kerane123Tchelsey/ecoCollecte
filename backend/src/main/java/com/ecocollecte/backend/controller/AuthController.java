package com.ecocollecte.backend.controller;

import com.ecocollecte.backend.dto.AuthResponse;
import com.ecocollecte.backend.dto.ConnexionRequest;
import com.ecocollecte.backend.dto.InscriptionRequest;
import com.ecocollecte.backend.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/inscription")
    public ResponseEntity<?> inscrire(@RequestBody InscriptionRequest demande) {
        try {
            AuthResponse resultat = authService.inscrire(demande);
            return ResponseEntity.status(HttpStatus.CREATED).body(resultat);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/connexion")
    public ResponseEntity<?> connecter(@RequestBody ConnexionRequest demande) {
        try {
            AuthResponse resultat = authService.connecter(demande);
            return ResponseEntity.ok(resultat);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
