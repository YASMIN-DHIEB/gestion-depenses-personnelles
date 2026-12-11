package com.gestiondepenses.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rapports_mensuels", uniqueConstraints = @UniqueConstraint(columnNames = {"id_utilisateur", "mois", "annee"}))
public class RapportMensuel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private Integer mois;

    @Column(nullable = false)
    private Integer annee;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal totalRevenus = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal totalDepenses = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal solde = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    protected RapportMensuel() {
    }

    public RapportMensuel(Integer mois, Integer annee, BigDecimal totalRevenus,
                          BigDecimal totalDepenses, Utilisateur utilisateur) {
        this.mois = mois;
        this.annee = annee;
        this.utilisateur = utilisateur;
        mettreAJour(totalRevenus, totalDepenses);
    }

    public Integer getId() { return id; }
    public Integer getMois() { return mois; }
    public Integer getAnnee() { return annee; }
    public BigDecimal getTotalRevenus() { return totalRevenus; }
    public BigDecimal getTotalDepenses() { return totalDepenses; }
    public BigDecimal getSolde() { return solde; }
    public Utilisateur getUtilisateur() { return utilisateur; }

    public void mettreAJour(BigDecimal totalRevenus, BigDecimal totalDepenses) {
        this.totalRevenus = totalRevenus;
        this.totalDepenses = totalDepenses;
        this.solde = totalRevenus.subtract(totalDepenses);
    }
}
