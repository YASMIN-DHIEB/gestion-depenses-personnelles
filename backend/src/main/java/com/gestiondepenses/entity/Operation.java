package com.gestiondepenses.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "operations")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_operation", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Operation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_operation")
    private Integer idOperation;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal montant;

    @Column(name = "date_operation", nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    protected Operation() {
    }

    protected Operation(BigDecimal montant, LocalDate date, String description, Utilisateur utilisateur) {
        this.montant = montant;
        this.date = date;
        this.description = description;
        this.utilisateur = utilisateur;
    }

    public Integer getIdOperation() {
        return idOperation;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void modifier(BigDecimal montant, LocalDate date, String description) {
        this.montant = montant;
        this.date = date;
        this.description = description;
    }
}
