package com.gestiondepenses.dto;

import javax.validation.constraints.NotBlank;

public class ConnexionRequest {
    @NotBlank(message = "Le nom d’utilisateur est obligatoire")
    private String nomUtilisateur;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String motDePasse;

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
