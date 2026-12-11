package com.gestiondepenses.config;

import com.gestiondepenses.entity.BudgetMensuel;
import com.gestiondepenses.entity.CategorieDepense;
import com.gestiondepenses.entity.Compte;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.RapportMensuel;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.repository.BudgetMensuelRepository;
import com.gestiondepenses.repository.CategorieDepenseRepository;
import com.gestiondepenses.repository.CompteRepository;
import com.gestiondepenses.repository.DepenseRepository;
import com.gestiondepenses.repository.RapportMensuelRepository;
import com.gestiondepenses.repository.RevenuRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@Profile("local")
public class LocalDataSeeder implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(LocalDataSeeder.class);
    private static final String DEMO_PASSWORD = "Demo123!";

    private final UtilisateurRepository utilisateurRepository;
    private final CompteRepository compteRepository;
    private final CategorieDepenseRepository categorieRepository;
    private final RevenuRepository revenuRepository;
    private final DepenseRepository depenseRepository;
    private final BudgetMensuelRepository budgetRepository;
    private final RapportMensuelRepository rapportRepository;
    private final PasswordEncoder passwordEncoder;

    public LocalDataSeeder(UtilisateurRepository utilisateurRepository, CompteRepository compteRepository,
                           CategorieDepenseRepository categorieRepository, RevenuRepository revenuRepository,
                           DepenseRepository depenseRepository, BudgetMensuelRepository budgetRepository,
                           RapportMensuelRepository rapportRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.compteRepository = compteRepository;
        this.categorieRepository = categorieRepository;
        this.revenuRepository = revenuRepository;
        this.depenseRepository = depenseRepository;
        this.budgetRepository = budgetRepository;
        this.rapportRepository = rapportRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (compteRepository.existsByNomUtilisateurIgnoreCase("demo.yasmine")
                && compteRepository.existsByNomUtilisateurIgnoreCase("demo.sami")) {
            LOGGER.info("Les données locales de démonstration existent déjà; aucune insertion effectuée.");
            return;
        }

        if (!compteRepository.existsByNomUtilisateurIgnoreCase("demo.yasmine")) {
            creerProfil("demo.yasmine", "Salaire", "Revenu complémentaire",
                    new String[]{"Logement Yasmine", "Alimentation Yasmine", "Transport Yasmine", "Factures Yasmine"},
                    new String[]{"850.000", "230.750", "65.000", "78.900"},
                    new String[]{"900.000", "400.000", "150.000", "200.000"},
                    "2450.000", "320.500", "2000.000");
        }

        if (!compteRepository.existsByNomUtilisateurIgnoreCase("demo.sami")) {
            creerProfil("demo.sami", "Salaire", "Cours particuliers",
                    new String[]{"Logement Sami", "Alimentation Sami", "Transport Sami", "Factures Sami"},
                    new String[]{"650.000", "190.250", "48.000", "62.750"},
                    new String[]{"700.000", "350.000", "120.000", "180.000"},
                    "1950.000", "250.000", "1600.000");
        }

        LOGGER.info("Données locales de démonstration créées pour les comptes disponibles.");
    }

    private void creerProfil(String nomUtilisateur, String premierRevenu, String secondRevenu,
                             String[] nomsCategories, String[] depenses, String[] limitesCategories,
                             String salaire, String revenuComplementaire, String limiteGenerale) {
        Utilisateur utilisateur = utilisateurRepository.save(new Utilisateur());
        compteRepository.save(new Compte(nomUtilisateur, passwordEncoder.encode(DEMO_PASSWORD), utilisateur));

        List<CategorieDepense> categories = new ArrayList<CategorieDepense>();
        for (String nom : nomsCategories) {
            categories.add(new CategorieDepense(nom, utilisateur));
        }
        categories = categorieRepository.saveAll(categories);

        YearMonth moisCourant = YearMonth.now();
        creerDonneesMensuelles(utilisateur, categories, moisCourant.minusMonths(1), premierRevenu, secondRevenu,
                salaire, revenuComplementaire, depenses, limitesCategories, limiteGenerale);
        creerDonneesMensuelles(utilisateur, categories, moisCourant, premierRevenu, secondRevenu,
                salaire, revenuComplementaire, depenses, limitesCategories, limiteGenerale);
    }

    private void creerDonneesMensuelles(Utilisateur utilisateur, List<CategorieDepense> categories, YearMonth mois,
                                        String premierRevenu, String secondRevenu, String salaire,
                                        String revenuComplementaire, String[] depenses, String[] limitesCategories,
                                        String limiteGenerale) {
        LocalDate premierJour = mois.atDay(1);
        revenuRepository.saveAll(Arrays.asList(
                new Revenu(montant(salaire), premierJour, premierRevenu, utilisateur),
                new Revenu(montant(revenuComplementaire), mois.atDay(15), secondRevenu, utilisateur)));

        List<Depense> depensesMensuelles = new ArrayList<Depense>();
        for (int i = 0; i < categories.size(); i++) {
            depensesMensuelles.add(new Depense(montant(depenses[i]), mois.atDay(3 + i * 5),
                    "Dépense de " + categories.get(i).getNom().toLowerCase(), utilisateur, categories.get(i)));
        }
        depenseRepository.saveAll(depensesMensuelles);

        List<BudgetMensuel> budgets = new ArrayList<BudgetMensuel>();
        budgets.add(new BudgetMensuel(mois.getMonthValue(), mois.getYear(), montant(limiteGenerale),
                utilisateur, null));
        for (int i = 0; i < categories.size(); i++) {
            budgets.add(new BudgetMensuel(mois.getMonthValue(), mois.getYear(), montant(limitesCategories[i]),
                    utilisateur, categories.get(i)));
        }
        budgetRepository.saveAll(budgets);

        BigDecimal totalRevenus = montant(salaire).add(montant(revenuComplementaire));
        BigDecimal totalDepenses = BigDecimal.ZERO;
        for (String depense : depenses) {
            totalDepenses = totalDepenses.add(montant(depense));
        }
        rapportRepository.save(new RapportMensuel(mois.getMonthValue(), mois.getYear(),
                totalRevenus, totalDepenses, utilisateur));
    }

    private BigDecimal montant(String valeur) {
        return new BigDecimal(valeur);
    }
}
