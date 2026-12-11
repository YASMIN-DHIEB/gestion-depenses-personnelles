package com.gestiondepenses.repository;

import com.gestiondepenses.entity.Revenu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;

public interface RevenuRepository extends JpaRepository<Revenu, Integer> {

    List<Revenu> findByUtilisateurIdUtilisateur(Integer utilisateurId);

    java.util.Optional<Revenu> findByIdOperationAndUtilisateurIdUtilisateur(Integer idOperation, Integer utilisateurId);

    List<Revenu> findByUtilisateurIdUtilisateurAndDateBetween(
            Integer utilisateurId, LocalDate debut, LocalDate fin);
}
