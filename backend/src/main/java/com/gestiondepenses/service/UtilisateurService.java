package com.gestiondepenses.service;

import com.gestiondepenses.dto.UtilisateurDto;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public UtilisateurDto creer() {
        return convertirEnDto(utilisateurRepository.save(new Utilisateur()));
    }

    @Transactional(readOnly = true)
    public List<UtilisateurDto> lister() {
        return utilisateurRepository.findAll().stream()
                .map(this::convertirEnDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UtilisateurDto obtenir(Integer id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + id + " introuvable."));
        return convertirEnDto(utilisateur);
    }

    private UtilisateurDto convertirEnDto(Utilisateur utilisateur) {
        return new UtilisateurDto(utilisateur.getIdUtilisateur());
    }
}
