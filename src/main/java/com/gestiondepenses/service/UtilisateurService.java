package com.gestiondepenses.service;
import com.gestiondepenses.dto.UtilisateurDto;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class UtilisateurService {
    private final UtilisateurRepository repository;
    public UtilisateurService(UtilisateurRepository repository) { this.repository = repository; }
    @Transactional
    public UtilisateurDto creer() { return dto(repository.save(new Utilisateur())); }
    @Transactional(readOnly = true)
    public List<UtilisateurDto> lister() { return repository.findAll().stream().map(this::dto).collect(Collectors.toList()); }
    @Transactional(readOnly = true)
    public UtilisateurDto obtenir(Integer id) { return dto(repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + id + " introuvable."))); }
    private UtilisateurDto dto(Utilisateur u) { return new UtilisateurDto(u.getIdUtilisateur()); }
}
