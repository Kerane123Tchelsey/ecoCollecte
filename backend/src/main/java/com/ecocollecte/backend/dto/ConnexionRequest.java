package com.ecocollecte.backend.dto;

public record ConnexionRequest(
        String email,
        String motDePasse
) {}
