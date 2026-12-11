package com.gestiondepenses.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OperationDto {

    private Integer idOperation;
    private BigDecimal montant;
    private LocalDate date;
    private String description;
    private Integer utilisateurId;
    private String type;
    private Integer categorieId;
    private String categorieNom;

    public OperationDto(Integer idOperation, BigDecimal montant, LocalDate date, String description,
                        Integer utilisateurId, String type, Integer categorieId, String categorieNom) {
        this.idOperation = idOperation;
        this.montant = montant;
        this.date = date;
        this.description = description;
        this.utilisateurId = utilisateurId;
        this.type = type;
        this.categorieId = categorieId;
        this.categorieNom = categorieNom;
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

    public Integer getUtilisateurId() {
        return utilisateurId;
    }

    public String getType() {
        return type;
    }

    public Integer getCategorieId() {
        return categorieId;
    }

    public String getCategorieNom() {
        return categorieNom;
    }
}
