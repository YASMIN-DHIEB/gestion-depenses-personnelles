package com.gestiondepenses.service;

import com.gestiondepenses.dto.CategorieDto;
import com.gestiondepenses.entity.CategorieDepense;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.CategorieDepenseRepository;
import com.gestiondepenses.repository.DepenseRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategorieService {
    private final CategorieDepenseRepository categorieRepository;
    private final DepenseRepository depenseRepository;
    private final UtilisateurRepository utilisateurRepository;

    public CategorieService(CategorieDepenseRepository categorieRepository, DepenseRepository depenseRepository,
                            UtilisateurRepository utilisateurRepository) {
        this.categorieRepository = categorieRepository;
        this.depenseRepository = depenseRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public CategorieDto creer(CategorieDto request, Integer utilisateurId) {
        String nom = request.getNom().trim();
        if (categorieRepository.existsByNomIgnoreCaseAndUtilisateurIdUtilisateur(nom, utilisateurId)
                || categorieRepository.existsByNomIgnoreCaseAndUtilisateurIsNull(nom)) {
            throw new ConflitException("Une catégorie portant ce nom existe déjà.");
        }
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Profil introuvable."));
        return convertir(categorieRepository.save(new CategorieDepense(nom, utilisateur)));
    }

    @Transactional(readOnly = true)
    public List<CategorieDto> lister(Integer utilisateurId) {
        return categorieRepository.findByUtilisateurIdUtilisateurOrUtilisateurIsNull(utilisateurId).stream()
                .map(this::convertir).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategorieDto obtenir(Integer id, Integer utilisateurId) {
        return convertir(trouverCategorie(id, utilisateurId));
    }

    @Transactional
    public CategorieDto modifier(Integer id, CategorieDto request, Integer utilisateurId) {
        CategorieDepense categorie = trouverCategorie(id, utilisateurId);
        String nom = request.getNom().trim();
        if (categorieRepository.existsByNomIgnoreCaseAndUtilisateurIdUtilisateurAndIdCategorieNot(
                nom, utilisateurId, id) || categorieRepository.existsByNomIgnoreCaseAndUtilisateurIsNull(nom)) {
            throw new ConflitException("Une catégorie portant ce nom existe déjà.");
        }
        categorie.modifierNom(nom);
        return convertir(categorie);
    }

    @Transactional
    public void supprimer(Integer id, Integer utilisateurId) {
        CategorieDepense categorie = trouverCategorie(id, utilisateurId);
        if (depenseRepository.existsByCategorieIdCategorie(id)) {
            throw new ConflitException("Cette catégorie est utilisée par des dépenses et ne peut pas être supprimée.");
        }
        categorieRepository.delete(categorie);
    }

    private CategorieDepense trouverCategorie(Integer id, Integer utilisateurId) {
        return categorieRepository.findByIdCategorieAndUtilisateurIdUtilisateur(id, utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable."));
    }

    private CategorieDto convertir(CategorieDepense categorie) {
        Integer ownerId = categorie.getUtilisateur() == null
                ? null : categorie.getUtilisateur().getIdUtilisateur();
        return new CategorieDto(categorie.getIdCategorie(), categorie.getNom(), ownerId);
    }
}
