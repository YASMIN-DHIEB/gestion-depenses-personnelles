package com.gestiondepenses.service;
import com.gestiondepenses.dto.OperationDto;
import com.gestiondepenses.dto.OperationRequest;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Operation;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.RevenuRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class RevenuService {
    private final RevenuRepository repository;
    private final UtilisateurRepository utilisateurs;
    public RevenuService(RevenuRepository repository, UtilisateurRepository utilisateurs) { this.repository = repository; this.utilisateurs = utilisateurs; }
    @Transactional
    public OperationDto creer(OperationRequest r) {
        Utilisateur u = utilisateurs.findById(r.getUtilisateurId()).orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + r.getUtilisateurId() + " introuvable."));
        return dto(repository.save(new Revenu(r.getMontant(), r.getDate(), r.getDescription().trim(), u)));
    }
    @Transactional(readOnly = true)
    public List<OperationDto> lister() { return repository.findAll().stream().map(this::dto).collect(Collectors.toList()); }
    @Transactional(readOnly = true)
    public OperationDto obtenir(Integer id) { return dto(repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Revenu " + id + " introuvable."))); }
    private OperationDto dto(Operation o) { return new OperationDto(o.getIdOperation(), o.getMontant(), o.getDate(), o.getDescription(), o.getUtilisateur().getIdUtilisateur(), "REVENU", null, null); }
}
