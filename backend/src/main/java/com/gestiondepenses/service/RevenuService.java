package com.gestiondepenses.service;

import com.gestiondepenses.dto.OperationDto;
import com.gestiondepenses.dto.OperationRequest;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.RevenuRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RevenuService {
    private final RevenuRepository revenuRepository;
    private final UtilisateurRepository utilisateurRepository;

    public RevenuService(RevenuRepository revenuRepository, UtilisateurRepository utilisateurRepository) {
        this.revenuRepository = revenuRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public OperationDto creer(OperationRequest request, Integer utilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Profil introuvable."));
        Revenu revenu = new Revenu(request.getMontant(), request.getDate(), request.getDescription().trim(), utilisateur);
        return convertir(revenuRepository.save(revenu));
    }

    @Transactional(readOnly = true)
    public List<OperationDto> lister(Integer utilisateurId) {
        return revenuRepository.findByUtilisateurIdUtilisateur(utilisateurId).stream()
                .map(this::convertir).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OperationDto obtenir(Integer id, Integer utilisateurId) {
        return convertir(trouverRevenu(id, utilisateurId));
    }

    @Transactional
    public OperationDto modifier(Integer id, OperationRequest request, Integer utilisateurId) {
        Revenu revenu = trouverRevenu(id, utilisateurId);
        revenu.modifier(request.getMontant(), request.getDate(), request.getDescription().trim());
        return convertir(revenu);
    }

    @Transactional
    public void supprimer(Integer id, Integer utilisateurId) {
        revenuRepository.delete(trouverRevenu(id, utilisateurId));
    }

    private Revenu trouverRevenu(Integer id, Integer utilisateurId) {
        return revenuRepository.findByIdOperationAndUtilisateurIdUtilisateur(id, utilisateurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Revenu introuvable."));
    }

    private OperationDto convertir(Revenu revenu) {
        return new OperationDto(revenu.getIdOperation(), revenu.getMontant(), revenu.getDate(),
                revenu.getDescription(), revenu.getUtilisateur().getIdUtilisateur(), "REVENU", null, null);
    }
}
