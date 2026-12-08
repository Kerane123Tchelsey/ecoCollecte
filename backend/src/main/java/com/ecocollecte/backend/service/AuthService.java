package com.ecocollecte.backend.service;

import com.ecocollecte.backend.dto.AuthResponse;
import com.ecocollecte.backend.dto.ConnexionRequest;
import com.ecocollecte.backend.dto.InscriptionRequest;
import com.ecocollecte.backend.entity.Client;
import com.ecocollecte.backend.entity.Eboueur;
import com.ecocollecte.backend.entity.Utilisateur;
import com.ecocollecte.backend.repository.UtilisateurRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse inscrire(InscriptionRequest demande) {

        if (demande == null) {
            throw new IllegalArgumentException("Les informations sont obligatoires.");
        }

        String nom = valeurObligatoire(demande.nom(), "Le nom");
        String email = valeurObligatoire(demande.email(), "L'adresse e-mail")
                .toLowerCase(Locale.ROOT);
        String motDePasse = valeurObligatoire(demande.motDePasse(), "Le mot de passe");
        String telephone = demande.telephone() == null ? "" : demande.telephone().trim();

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("L'adresse e-mail est invalide.");
        }

        if (motDePasse.length() < 8) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères.");
        }

        if (utilisateurRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Cette adresse e-mail est déjà utilisée.");
        }

        String role = valeurObligatoire(demande.role(), "Le rôle")
                .toUpperCase(Locale.ROOT);

        String motDePasseChiffre = passwordEncoder.encode(motDePasse);

        Utilisateur utilisateur;

        switch (role) {
            case "CLIENT" -> {
                String adresse = valeurObligatoire(
                        demande.adresse(), "L'adresse du client");

                utilisateur = new Client(
                        nom, telephone, email, motDePasseChiffre, adresse);
            }

            case "EBOUEUR", "ÉBOUEUR" -> utilisateur = new Eboueur(
                    nom, telephone, email, motDePasseChiffre, true);

            default -> throw new IllegalArgumentException(
                    "Rôle non autorisé pour l'inscription.");
        }

        Utilisateur enregistre = utilisateurRepository.save(utilisateur);

        return convertirEnReponse(enregistre);
    }

    public AuthResponse connecter(ConnexionRequest demande) {

        if (demande == null) {
            throw new IllegalArgumentException(
                    "Les informations de connexion sont obligatoires.");
        }

        String email = valeurObligatoire(demande.email(), "L'adresse e-mail")
                .toLowerCase(Locale.ROOT);
        String motDePasse = valeurObligatoire(
                demande.motDePasse(), "Le mot de passe");

        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Adresse e-mail ou mot de passe incorrect."));

        String motDePasseEnregistre = utilisateur.getMotDePasse();

        boolean motDePasseValide;

        if (motDePasseEnregistre != null
                && motDePasseEnregistre.startsWith("$2")) {
            motDePasseValide = passwordEncoder.matches(
                    motDePasse, motDePasseEnregistre);
        } else {
            // Compatibilité avec les anciens mots de passe enregistrés en clair.
            motDePasseValide = motDePasse.equals(motDePasseEnregistre);

            // Migration automatique vers BCrypt après une connexion réussie.
            if (motDePasseValide) {
                utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
                utilisateurRepository.save(utilisateur);
            }
        }

        if (!motDePasseValide) {
            throw new IllegalArgumentException(
                    "Adresse e-mail ou mot de passe incorrect.");
        }

        return convertirEnReponse(utilisateur);
    }

    private String valeurObligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(champ + " est obligatoire.");
        }
        return valeur.trim();
    }

    private AuthResponse convertirEnReponse(Utilisateur utilisateur) {

        String role;
        String adresse = "";

        if (utilisateur instanceof Client client) {
            role = "Client";
            adresse = client.getAdresse();
        } else if (utilisateur instanceof Eboueur) {
            role = "Éboueur";
        } else {
            role = "Gestionnaire";
        }

        return new AuthResponse(
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getTelephone(),
                utilisateur.getEmail(),
                role,
                adresse
        );
    }
}
