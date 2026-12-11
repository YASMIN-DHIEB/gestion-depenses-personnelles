package com.gestiondepenses.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

public class BudgetRequest {
    @NotNull
    @Min(1)
    @Max(12)
    private Integer mois;

    @NotNull
    @Min(2000)
    @Max(9999)
    private Integer annee;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 9, fraction = 3)
    private BigDecimal montantLimite;

    @Positive
    private Integer categorieId;

    public Integer getMois() { return mois; }
    public void setMois(Integer mois) { this.mois = mois; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
    public BigDecimal getMontantLimite() { return montantLimite; }
    public void setMontantLimite(BigDecimal montantLimite) { this.montantLimite = montantLimite; }
    public Integer getCategorieId() { return categorieId; }
    public void setCategorieId(Integer categorieId) { this.categorieId = categorieId; }
}
