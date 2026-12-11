package com.gestiondepenses.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "budgets_mensuels",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_utilisateur", "annee", "mois", "id_categorie"}))
public class BudgetMensuel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer mois;

    @Column(nullable = false)
    private Integer annee;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal montantLimite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categorie")
    private CategorieDepense categorie;

    protected BudgetMensuel() {
    }

    public BudgetMensuel(Integer mois, Integer annee, BigDecimal montantLimite,
                         Utilisateur utilisateur, CategorieDepense categorie) {
        this.mois = mois;
        this.annee = annee;
        this.montantLimite = montantLimite;
        this.utilisateur = utilisateur;
        this.categorie = categorie;
    }

    public Integer getId() { return id; }
    public Integer getMois() { return mois; }
    public Integer getAnnee() { return annee; }
    public BigDecimal getMontantLimite() { return montantLimite; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public CategorieDepense getCategorie() { return categorie; }

    public void modifier(Integer mois, Integer annee, BigDecimal montantLimite, CategorieDepense categorie) {
        this.mois = mois;
        this.annee = annee;
        this.montantLimite = montantLimite;
        this.categorie = categorie;
    }
}
