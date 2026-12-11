package com.gestiondepenses.service;

import com.gestiondepenses.dto.RapportMensuelDto;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.RapportMensuel;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.DepenseRepository;
import com.gestiondepenses.repository.RapportMensuelRepository;
import com.gestiondepenses.repository.RevenuRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RapportMensuelService {
    private final RapportMensuelRepository rapportRepository;
    private final RevenuRepository revenuRepository;
    private final DepenseRepository depenseRepository;
    private final UtilisateurRepository utilisateurRepository;

    public RapportMensuelService(RapportMensuelRepository rapportRepository, RevenuRepository revenuRepository,
                                 DepenseRepository depenseRepository, UtilisateurRepository utilisateurRepository) {
        this.rapportRepository = rapportRepository;
        this.revenuRepository = revenuRepository;
        this.depenseRepository = depenseRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public RapportMensuelDto generer(Integer annee, Integer mois, Integer utilisateurId) {
        LocalDate debut = LocalDate.of(annee, mois, 1);
        LocalDate fin = debut.plusMonths(1).minusDays(1);
        BigDecimal revenus = total(revenuRepository.findByUtilisateurIdUtilisateurAndDateBetween(
                utilisateurId, debut, fin).stream().map(Revenu::getMontant).collect(java.util.stream.Collectors.toList()));
        BigDecimal depenses = total(depenseRepository.findByUtilisateurIdUtilisateurAndDateBetween(
                utilisateurId, debut, fin).stream().map(Depense::getMontant).collect(java.util.stream.Collectors.toList()));
        RapportMensuel rapport = rapportRepository.findByUtilisateurIdUtilisateurAndAnneeAndMois(
                        utilisateurId, annee, mois)
                .orElseGet(() -> new RapportMensuel(mois, annee, BigDecimal.ZERO, BigDecimal.ZERO,
                        utilisateurRepository.findById(utilisateurId)
                                .orElseThrow(() -> new RessourceIntrouvableException("Profil introuvable."))));
        rapport.mettreAJour(revenus, depenses);
        rapport = rapportRepository.save(rapport);
        return new RapportMensuelDto(rapport.getMois(), rapport.getAnnee(), rapport.getTotalRevenus(),
                rapport.getTotalDepenses(), rapport.getSolde());
    }

    private BigDecimal total(List<BigDecimal> montants) {
        return montants.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
