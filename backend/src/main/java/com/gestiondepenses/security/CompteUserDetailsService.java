package com.gestiondepenses.security;

import com.gestiondepenses.entity.Compte;
import com.gestiondepenses.repository.CompteRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompteUserDetailsService implements UserDetailsService {
    private final CompteRepository compteRepository;

    public CompteUserDetailsService(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String nomUtilisateur) throws UsernameNotFoundException {
        Compte compte = compteRepository.findByNomUtilisateurIgnoreCase(nomUtilisateur)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable"));
        return new ComptePrincipal(compte);
    }
}
