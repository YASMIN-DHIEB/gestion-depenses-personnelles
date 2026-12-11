package com.gestiondepenses.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class CategorieDto {

    private Integer idCategorie;
    private Integer utilisateurId;

    @NotBlank(message = "Le nom de la catégorie est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    private String nom;

    public CategorieDto() {
    }

    public CategorieDto(Integer idCategorie, String nom) {
        this.idCategorie = idCategorie;
        this.nom = nom;
    }

    public CategorieDto(Integer idCategorie, String nom, Integer utilisateurId) {
        this.idCategorie = idCategorie;
        this.nom = nom;
        this.utilisateurId = utilisateurId;
    }

    public Integer getIdCategorie() {
        return idCategorie;
    }

    public void setIdCategorie(Integer idCategorie) {
        this.idCategorie = idCategorie;
    }

    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Integer utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
