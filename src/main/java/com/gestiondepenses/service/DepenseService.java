package com.gestiondepenses.service;
import com.gestiondepenses.dto.OperationDto;
import com.gestiondepenses.dto.OperationRequest;
import com.gestiondepenses.entity.CategorieDepense;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.Operation;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.CategorieDepenseRepository;
import com.gestiondepenses.repository.DepenseRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class DepenseService {
    private final DepenseRepository repository;
    private final UtilisateurRepository utilisateurs;
    private final CategorieDepenseRepository categories;
    public DepenseService(DepenseRepository repository, UtilisateurRepository utilisateurs, CategorieDepenseRepository categories) { this.repository = repository; this.utilisateurs = utilisateurs; this.categories = categories; }
    @Transactional
    public OperationDto creer(OperationRequest r) {
        Utilisateur u = utilisateurs.findById(r.getUtilisateurId()).orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + r.getUtilisateurId() + " introuvable."));
        CategorieDepense c = r.getCategorieId() == null ? null : categories.findById(r.getCategorieId()).orElseThrow(() -> new RessourceIntrouvableException("Catégorie " + r.getCategorieId() + " introuvable."));
        return dto(repository.save(new Depense(r.getMontant(), r.getDate(), r.getDescription().trim(), u, c)));
    }
    @Transactional(readOnly = true)
    public List<OperationDto> lister() { return repository.findAll().stream().map(this::dto).collect(Collectors.toList()); }
    @Transactional(readOnly = true)
    public OperationDto obtenir(Integer id) { return dto(repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Dépense " + id + " introuvable."))); }
    private OperationDto dto(Operation o) {
        Depense d = (Depense) o;
        return new OperationDto(d.getIdOperation(), d.getMontant(), d.getDate(), d.getDescription(), d.getUtilisateur().getIdUtilisateur(), "DEPENSE",
                d.getCategorie() == null ? null : d.getCategorie().getIdCategorie(), d.getCategorie() == null ? null : d.getCategorie().getNom());
    }
}
