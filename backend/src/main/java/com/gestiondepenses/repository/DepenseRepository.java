package com.gestiondepenses.repository;

import com.gestiondepenses.entity.Depense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;

public interface DepenseRepository extends JpaRepository<Depense, Integer> {

    List<Depense> findByUtilisateurIdUtilisateur(Integer utilisateurId);

    java.util.Optional<Depense> findByIdOperationAndUtilisateurIdUtilisateur(Integer idOperation, Integer utilisateurId);

    List<Depense> findByCategorieIdCategorie(Integer categorieId);

    boolean existsByCategorieIdCategorie(Integer categorieId);

    List<Depense> findByUtilisateurIdUtilisateurAndDateBetween(
            Integer utilisateurId, LocalDate debut, LocalDate fin);
}
