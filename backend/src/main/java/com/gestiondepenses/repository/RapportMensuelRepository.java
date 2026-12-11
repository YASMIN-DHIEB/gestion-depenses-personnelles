package com.gestiondepenses.repository;

import com.gestiondepenses.entity.RapportMensuel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RapportMensuelRepository extends JpaRepository<RapportMensuel, Integer> {
    Optional<RapportMensuel> findByUtilisateurIdUtilisateurAndAnneeAndMois(
            Integer utilisateurId, Integer annee, Integer mois);
}
