package com.gestiondepenses.security;

import com.gestiondepenses.entity.Compte;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class ComptePrincipal implements UserDetails {
    private final Integer compteId;
    private final Integer utilisateurId;
    private final String nomUtilisateur;
    private final String motDePasseHash;

    public ComptePrincipal(Compte compte) {
        this.compteId = compte.getId();
        this.utilisateurId = compte.getUtilisateur().getIdUtilisateur();
        this.nomUtilisateur = compte.getNomUtilisateur();
        this.motDePasseHash = compte.getMotDePasseHash();
    }

    public Integer getCompteId() { return compteId; }
    public Integer getUtilisateurId() { return utilisateurId; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() { return motDePasseHash; }

    @Override
    public String getUsername() { return nomUtilisateur; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
