package com.gestiondepenses.repository;

import com.gestiondepenses.entity.CategorieDepense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategorieDepenseRepository extends JpaRepository<CategorieDepense, Integer> {

    List<CategorieDepense> findByUtilisateurIdUtilisateurOrUtilisateurIsNull(Integer utilisateurId);

    Optional<CategorieDepense> findByIdCategorieAndUtilisateurIdUtilisateur(Integer idCategorie, Integer utilisateurId);

    boolean existsByNomIgnoreCaseAndUtilisateurIsNull(String nom);

    boolean existsByNomIgnoreCaseAndUtilisateurIdUtilisateur(String nom, Integer utilisateurId);

    boolean existsByNomIgnoreCaseAndUtilisateurIdUtilisateurAndIdCategorieNot(
            String nom, Integer utilisateurId, Integer idCategorie);

    Optional<CategorieDepense> findByIdCategorieAndUtilisateurIdUtilisateurOrIdCategorieAndUtilisateurIsNull(
            Integer idCategorie, Integer utilisateurId, Integer sharedId);
}
