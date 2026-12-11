package com.gestiondepenses.repository;

import com.gestiondepenses.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompteRepository extends JpaRepository<Compte, Integer> {
    Optional<Compte> findByNomUtilisateurIgnoreCase(String nomUtilisateur);

    boolean existsByNomUtilisateurIgnoreCase(String nomUtilisateur);
}
