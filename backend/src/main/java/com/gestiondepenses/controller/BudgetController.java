package com.gestiondepenses.controller;

import com.gestiondepenses.dto.BudgetDto;
import com.gestiondepenses.dto.BudgetRequest;
import com.gestiondepenses.security.ComptePrincipal;
import com.gestiondepenses.service.BudgetService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@Validated
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetDto> lister(@RequestParam @Min(2000) @Max(9999) Integer annee,
                                  @RequestParam @Min(1) @Max(12) Integer mois,
                                  @AuthenticationPrincipal ComptePrincipal principal) {
        return budgetService.lister(principal.getUtilisateurId(), annee, mois);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetDto creer(@Valid @RequestBody BudgetRequest request,
                           @AuthenticationPrincipal ComptePrincipal principal) {
        return budgetService.creer(request, principal.getUtilisateurId());
    }

    @PutMapping("/{id}")
    public BudgetDto modifier(@PathVariable Integer id, @Valid @RequestBody BudgetRequest request,
                              @AuthenticationPrincipal ComptePrincipal principal) {
        return budgetService.modifier(id, request, principal.getUtilisateurId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Integer id, @AuthenticationPrincipal ComptePrincipal principal) {
        budgetService.supprimer(id, principal.getUtilisateurId());
    }
}
