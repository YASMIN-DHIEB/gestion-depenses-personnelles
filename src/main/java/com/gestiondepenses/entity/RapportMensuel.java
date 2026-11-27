package com.gestiondepenses.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rapports_mensuels", uniqueConstraints = @UniqueConstraint(columnNames = {"id_utilisateur", "mois", "annee"}))
public class RapportMensuel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false) private Integer mois;
    @Column(nullable = false) private Integer annee;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal totalRevenus = BigDecimal.ZERO;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal totalDepenses = BigDecimal.ZERO;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal solde = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    protected RapportMensuel() { }
}
