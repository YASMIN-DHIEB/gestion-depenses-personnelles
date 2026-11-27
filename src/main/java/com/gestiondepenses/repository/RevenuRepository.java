package com.gestiondepenses.repository;
import com.gestiondepenses.entity.Revenu;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RevenuRepository extends JpaRepository<Revenu, Integer> {
    List<Revenu> findByUtilisateurIdUtilisateur(Integer utilisateurId);
}
