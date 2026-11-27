package com.gestiondepenses.service;
import com.gestiondepenses.dto.CategorieDto;
import com.gestiondepenses.entity.CategorieDepense;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.repository.CategorieDepenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class CategorieService {
    private final CategorieDepenseRepository repository;
    public CategorieService(CategorieDepenseRepository repository) { this.repository = repository; }
    @Transactional
    public CategorieDto creer(CategorieDto request) {
        String nom = request.getNom().trim();
        if (repository.existsByNomIgnoreCase(nom)) throw new ConflitException("Une catégorie portant ce nom existe déjà.");
        return dto(repository.save(new CategorieDepense(nom)));
    }
    @Transactional(readOnly = true)
    public List<CategorieDto> lister() { return repository.findAll().stream().map(this::dto).collect(Collectors.toList()); }
    @Transactional(readOnly = true)
    public CategorieDto obtenir(Integer id) { return dto(repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Catégorie " + id + " introuvable."))); }
    private CategorieDto dto(CategorieDepense c) { return new CategorieDto(c.getIdCategorie(), c.getNom()); }
}
