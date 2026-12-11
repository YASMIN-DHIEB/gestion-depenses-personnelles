package com.gestiondepenses.service;

import com.gestiondepenses.dto.BudgetDto;
import com.gestiondepenses.dto.BudgetRequest;
import com.gestiondepenses.entity.BudgetMensuel;
import com.gestiondepenses.entity.CategorieDepense;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.BudgetMensuelRepository;
import com.gestiondepenses.repository.CategorieDepenseRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetService {
    private final BudgetMensuelRepository budgetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CategorieDepenseRepository categorieRepository;

    public BudgetService(BudgetMensuelRepository budgetRepository, UtilisateurRepository utilisateurRepository,
                         CategorieDepenseRepository categorieRepository) {
        this.budgetRepository = budgetRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.categorieRepository = categorieRepository;
    }

    @Transactional(readOnly = true)
    public List<BudgetDto> lister(Integer utilisateurId, Integer annee, Integer mois) {
        return budgetRepository.findByUtilisateurIdUtilisateurAndAnneeAndMois(utilisateurId, annee, mois)
                .stream().map(this::convertir).collect(Collectors.toList());
    }

    @Transactional
    public BudgetDto creer(BudgetRequest request, Integer utilisateurId) {
        CategorieDepense categorie = trouverCategorie(request.getCategorieId(), utilisateurId);
        verifierUnicite(request, utilisateurId, null);
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Profil introuvable."));
        return convertir(budgetRepository.save(new BudgetMensuel(
                request.getMois(), request.getAnnee(), request.getMontantLimite(), utilisateur, categorie)));
    }

    @Transactional
    public BudgetDto modifier(Integer id, BudgetRequest request, Integer utilisateurId) {
        BudgetMensuel budget = trouverBudget(id, utilisateurId);
        CategorieDepense categorie = trouverCategorie(request.getCategorieId(), utilisateurId);
        verifierUnicite(request, utilisateurId, id);
        budget.modifier(request.getMois(), request.getAnnee(), request.getMontantLimite(), categorie);
        return convertir(budget);
    }

    @Transactional
    public void supprimer(Integer id, Integer utilisateurId) {
        budgetRepository.delete(trouverBudget(id, utilisateurId));
    }

    private void verifierUnicite(BudgetRequest request, Integer utilisateurId, Integer excludedId) {
        boolean existe;
        if (request.getCategorieId() == null) {
            existe = excludedId == null
                    ? budgetRepository.existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIsNull(
                            utilisateurId, request.getAnnee(), request.getMois())
                    : budgetRepository.existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIsNullAndIdNot(
                            utilisateurId, request.getAnnee(), request.getMois(), excludedId);
        } else {
            existe = excludedId == null
                    ? budgetRepository.existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIdCategorie(
                            utilisateurId, request.getAnnee(), request.getMois(), request.getCategorieId())
                    : budgetRepository.existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIdCategorieAndIdNot(
                            utilisateurId, request.getAnnee(), request.getMois(),
                            request.getCategorieId(), excludedId);
        }
        if (existe) {
            throw new ConflitException("Un budget existe déjà pour cette période et cette catégorie.");
        }
    }

    private BudgetMensuel trouverBudget(Integer id, Integer utilisateurId) {
        return budgetRepository.findByIdAndUtilisateurIdUtilisateur(id, utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Budget introuvable."));
    }

    private CategorieDepense trouverCategorie(Integer categorieId, Integer utilisateurId) {
        if (categorieId == null) return null;
        return categorieRepository.findByIdCategorieAndUtilisateurIdUtilisateur(categorieId, utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable."));
    }

    private BudgetDto convertir(BudgetMensuel budget) {
        CategorieDepense categorie = budget.getCategorie();
        return new BudgetDto(budget.getId(), budget.getMois(), budget.getAnnee(), budget.getMontantLimite(),
                categorie == null ? null : categorie.getIdCategorie(),
                categorie == null ? null : categorie.getNom());
    }
}
