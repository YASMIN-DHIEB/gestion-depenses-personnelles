package com.gestiondepenses.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("DEPENSE")
public class Depense extends Operation {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categorie")
    private CategorieDepense categorie;

    protected Depense() {
    }

    public Depense(BigDecimal montant, LocalDate date, String description, Utilisateur utilisateur, CategorieDepense categorie) {
        super(montant, date, description, utilisateur);
        this.categorie = categorie;
    }

    public CategorieDepense getCategorie() {
        return categorie;
    }

    public void modifierCategorie(CategorieDepense categorie) {
        this.categorie = categorie;
    }
}
