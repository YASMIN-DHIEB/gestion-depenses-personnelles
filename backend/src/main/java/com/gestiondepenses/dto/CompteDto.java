package com.gestiondepenses.dto;

public class CompteDto {
    private final String nomUtilisateur;
    private final Integer idUtilisateur;

    public CompteDto(String nomUtilisateur, Integer idUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
        this.idUtilisateur = idUtilisateur;
    }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public Integer getIdUtilisateur() { return idUtilisateur; }
}
