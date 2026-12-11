package com.gestiondepenses.dto;

import java.math.BigDecimal;

public class BudgetDto {
    private final Integer id;
    private final Integer mois;
    private final Integer annee;
    private final BigDecimal montantLimite;
    private final Integer categorieId;
    private final String categorieNom;

    public BudgetDto(Integer id, Integer mois, Integer annee, BigDecimal montantLimite,
                     Integer categorieId, String categorieNom) {
        this.id = id;
        this.mois = mois;
        this.annee = annee;
        this.montantLimite = montantLimite;
        this.categorieId = categorieId;
        this.categorieNom = categorieNom;
    }

    public Integer getId() { return id; }
    public Integer getMois() { return mois; }
    public Integer getAnnee() { return annee; }
    public BigDecimal getMontantLimite() { return montantLimite; }
    public Integer getCategorieId() { return categorieId; }
    public String getCategorieNom() { return categorieNom; }
}
