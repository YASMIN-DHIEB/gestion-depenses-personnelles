package com.gestiondepenses.repository;
import com.gestiondepenses.entity.Depense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DepenseRepository extends JpaRepository<Depense, Integer> {
    List<Depense> findByUtilisateurIdUtilisateur(Integer utilisateurId);
    List<Depense> findByCategorieIdCategorie(Integer categorieId);
}
