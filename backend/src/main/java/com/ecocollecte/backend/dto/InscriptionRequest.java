package com.ecocollecte.backend.dto;

public record InscriptionRequest(
        String nom,
        String telephone,
        String email,
        String motDePasse,
        String role,
        String adresse
) {}
