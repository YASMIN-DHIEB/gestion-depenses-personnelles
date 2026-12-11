package com.gestiondepenses.controller;
import com.gestiondepenses.dto.CategorieDto;
import com.gestiondepenses.service.CategorieService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.gestiondepenses.security.ComptePrincipal;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {
    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieDto creer(@Valid @RequestBody CategorieDto request,
                              @AuthenticationPrincipal ComptePrincipal principal) {
        return categorieService.creer(request, principal.getUtilisateurId());
    }

    @GetMapping
    public List<CategorieDto> lister(@AuthenticationPrincipal ComptePrincipal principal) {
        return categorieService.lister(principal.getUtilisateurId());
    }

    @GetMapping("/{id}")
    public CategorieDto obtenir(@PathVariable Integer id, @AuthenticationPrincipal ComptePrincipal principal) {
        return categorieService.obtenir(id, principal.getUtilisateurId());
    }

    @PutMapping("/{id}")
    public CategorieDto modifier(@PathVariable Integer id, @Valid @RequestBody CategorieDto request,
                                 @AuthenticationPrincipal ComptePrincipal principal) {
        return categorieService.modifier(id, request, principal.getUtilisateurId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Integer id, @AuthenticationPrincipal ComptePrincipal principal) {
        categorieService.supprimer(id, principal.getUtilisateurId());
    }
}
