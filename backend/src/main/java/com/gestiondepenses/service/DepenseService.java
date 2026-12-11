package com.gestiondepenses.service;

import com.gestiondepenses.dto.OperationDto;
import com.gestiondepenses.dto.OperationRequest;
import com.gestiondepenses.entity.CategorieDepense;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.CategorieDepenseRepository;
import com.gestiondepenses.repository.DepenseRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepenseService {
    private final DepenseRepository depenseRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CategorieDepenseRepository categorieRepository;

    public DepenseService(DepenseRepository depenseRepository, UtilisateurRepository utilisateurRepository,
                          CategorieDepenseRepository categorieRepository) {
        this.depenseRepository = depenseRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.categorieRepository = categorieRepository;
    }

    @Transactional
    public OperationDto creer(OperationRequest request, Integer utilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Profil introuvable."));
        Depense depense = new Depense(request.getMontant(), request.getDate(), request.getDescription().trim(),
                utilisateur, trouverCategorie(request.getCategorieId(), utilisateurId));
        return convertir(depenseRepository.save(depense));
    }

    @Transactional(readOnly = true)
    public List<OperationDto> lister(Integer utilisateurId) {
        return depenseRepository.findByUtilisateurIdUtilisateur(utilisateurId).stream()
                .map(this::convertir).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OperationDto obtenir(Integer id, Integer utilisateurId) {
        return convertir(trouverDepense(id, utilisateurId));
    }

    @Transactional
    public OperationDto modifier(Integer id, OperationRequest request, Integer utilisateurId) {
        Depense depense = trouverDepense(id, utilisateurId);
        depense.modifier(request.getMontant(), request.getDate(), request.getDescription().trim());
        depense.modifierCategorie(trouverCategorie(request.getCategorieId(), utilisateurId));
        return convertir(depense);
    }

    @Transactional
    public void supprimer(Integer id, Integer utilisateurId) {
        depenseRepository.delete(trouverDepense(id, utilisateurId));
    }

    private Depense trouverDepense(Integer id, Integer utilisateurId) {
        return depenseRepository.findByIdOperationAndUtilisateurIdUtilisateur(id, utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Dépense introuvable."));
    }

    private CategorieDepense trouverCategorie(Integer categorieId, Integer utilisateurId) {
        if (categorieId == null) return null;
        return categorieRepository.findByIdCategorieAndUtilisateurIdUtilisateurOrIdCategorieAndUtilisateurIsNull(
                        categorieId, utilisateurId, categorieId)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable."));
    }

    private OperationDto convertir(Depense depense) {
        CategorieDepense categorie = depense.getCategorie();
        return new OperationDto(depense.getIdOperation(), depense.getMontant(), depense.getDate(),
                depense.getDescription(), depense.getUtilisateur().getIdUtilisateur(), "DEPENSE",
                categorie == null ? null : categorie.getIdCategorie(), categorie == null ? null : categorie.getNom());
    }
}
