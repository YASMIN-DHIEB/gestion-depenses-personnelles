package com.gestiondepenses.entity;

import javax.persistence.*;

@Entity
@Table(name = "categories_depense", uniqueConstraints = @UniqueConstraint(columnNames = {"id_utilisateur", "nom"}))
public class CategorieDepense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categorie")
    private Integer idCategorie;

    @Column(nullable = false, length = 100)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    protected CategorieDepense() {
    }

    public CategorieDepense(String nom, Utilisateur utilisateur) {
        this.nom = nom;
        this.utilisateur = utilisateur;
    }

    public Integer getIdCategorie() {
        return idCategorie;
    }

    public String getNom() {
        return nom;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void modifierNom(String nom) {
        this.nom = nom;
    }
}
