package com.gestiondepenses.repository;

import com.gestiondepenses.entity.BudgetMensuel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetMensuelRepository extends JpaRepository<BudgetMensuel, Integer> {
    List<BudgetMensuel> findByUtilisateurIdUtilisateurAndAnneeAndMois(Integer utilisateurId, Integer annee, Integer mois);
    Optional<BudgetMensuel> findByIdAndUtilisateurIdUtilisateur(Integer id, Integer utilisateurId);
    boolean existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIsNull(
            Integer utilisateurId, Integer annee, Integer mois);
    boolean existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIdCategorie(
            Integer utilisateurId, Integer annee, Integer mois, Integer categorieId);
    boolean existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIsNullAndIdNot(
            Integer utilisateurId, Integer annee, Integer mois, Integer id);
    boolean existsByUtilisateurIdUtilisateurAndAnneeAndMoisAndCategorieIdCategorieAndIdNot(
            Integer utilisateurId, Integer annee, Integer mois, Integer categorieId, Integer id);
}
