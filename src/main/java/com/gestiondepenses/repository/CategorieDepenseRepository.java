package com.gestiondepenses.repository;
import com.gestiondepenses.entity.CategorieDepense;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategorieDepenseRepository extends JpaRepository<CategorieDepense, Integer> {
    boolean existsByNomIgnoreCase(String nom);
}
