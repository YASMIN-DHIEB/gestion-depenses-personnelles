package com.gestiondepenses.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class InscriptionRequest {
    @NotBlank(message = "Le nom d’utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d’utilisateur doit contenir de 3 à 50 caractères")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Utilisez uniquement des lettres, chiffres, points, tirets et caractères _")
    private String nomUtilisateur;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 72, message = "Le mot de passe doit contenir de 8 à 72 caractères")
    private String motDePasse;

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
