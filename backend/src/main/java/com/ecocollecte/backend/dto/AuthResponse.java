package com.ecocollecte.backend.dto;

public record AuthResponse(
        Long id,
        String nom,
        String telephone,
        String email,
        String role,
        String adresse
) {}
