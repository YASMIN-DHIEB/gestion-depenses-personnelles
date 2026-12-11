package com.gestiondepenses.entity;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("REVENU")
public class Revenu extends Operation {
    protected Revenu() {
    }

    public Revenu(BigDecimal montant, LocalDate date, String description, Utilisateur utilisateur) {
        super(montant, date, description, utilisateur);
    }
}
