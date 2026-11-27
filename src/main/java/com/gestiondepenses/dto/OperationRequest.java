package com.gestiondepenses.dto;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public class OperationRequest {
    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit être strictement positif")
    @Digits(integer = 10, fraction = 2, message = "Le montant doit avoir au plus 2 décimales")
    private BigDecimal montant;
    @NotNull(message = "La date est obligatoire")
    private LocalDate date;
    @NotBlank(message = "La description est obligatoire")
    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;
    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    @Positive(message = "L'identifiant de l'utilisateur doit être positif")
    private Integer utilisateurId;
    @Positive(message = "L'identifiant de catégorie doit être positif")
    private Integer categorieId;
    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Integer utilisateurId) { this.utilisateurId = utilisateurId; }
    public Integer getCategorieId() { return categorieId; }
    public void setCategorieId(Integer categorieId) { this.categorieId = categorieId; }
}
