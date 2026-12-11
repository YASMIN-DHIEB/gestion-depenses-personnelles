package com.gestiondepenses.service;

import com.gestiondepenses.dto.CompteDto;
import com.gestiondepenses.dto.InscriptionRequest;
import com.gestiondepenses.entity.Compte;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.repository.CompteRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import com.gestiondepenses.security.ComptePrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final CompteRepository compteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(CompteRepository compteRepository, UtilisateurRepository utilisateurRepository,
                       PasswordEncoder passwordEncoder) {
        this.compteRepository = compteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CompteDto inscrire(InscriptionRequest request) {
        String nomUtilisateur = request.getNomUtilisateur().trim().toLowerCase(Locale.ROOT);
        if (compteRepository.existsByNomUtilisateurIgnoreCase(nomUtilisateur)) {
            throw new ConflitException("Ce nom d’utilisateur est déjà utilisé.");
        }

        Utilisateur utilisateur = utilisateurRepository.save(new Utilisateur());
        Compte compte = compteRepository.save(new Compte(
                nomUtilisateur, passwordEncoder.encode(request.getMotDePasse()), utilisateur));
        return convertir(compte);
    }

    public CompteDto convertir(ComptePrincipal principal) {
        return new CompteDto(principal.getUsername(), principal.getUtilisateurId());
    }

    private CompteDto convertir(Compte compte) {
        return new CompteDto(compte.getNomUtilisateur(), compte.getUtilisateur().getIdUtilisateur());
    }
}
