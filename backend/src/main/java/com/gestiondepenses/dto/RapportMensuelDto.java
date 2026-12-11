package com.gestiondepenses.dto;

import java.math.BigDecimal;

public class RapportMensuelDto {
    private final Integer mois;
    private final Integer annee;
    private final BigDecimal totalRevenus;
    private final BigDecimal totalDepenses;
    private final BigDecimal solde;

    public RapportMensuelDto(Integer mois, Integer annee, BigDecimal totalRevenus,
                             BigDecimal totalDepenses, BigDecimal solde) {
        this.mois = mois;
        this.annee = annee;
        this.totalRevenus = totalRevenus;
        this.totalDepenses = totalDepenses;
        this.solde = solde;
    }

    public Integer getMois() { return mois; }
    public Integer getAnnee() { return annee; }
    public BigDecimal getTotalRevenus() { return totalRevenus; }
    public BigDecimal getTotalDepenses() { return totalDepenses; }
    public BigDecimal getSolde() { return solde; }
}
