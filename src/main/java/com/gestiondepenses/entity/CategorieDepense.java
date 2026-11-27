package com.gestiondepenses.entity;

import javax.persistence.*;

@Entity
@Table(name = "categories_depense", uniqueConstraints = @UniqueConstraint(columnNames = "nom"))
public class CategorieDepense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categorie")
    private Integer idCategorie;

    @Column(nullable = false, length = 100, unique = true)
    private String nom;

    protected CategorieDepense() { }
    public CategorieDepense(String nom) { this.nom = nom; }
    public Integer getIdCategorie() { return idCategorie; }
    public String getNom() { return nom; }
}
