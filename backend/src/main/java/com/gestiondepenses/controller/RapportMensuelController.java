package com.gestiondepenses.controller;

import com.gestiondepenses.dto.RapportMensuelDto;
import com.gestiondepenses.security.ComptePrincipal;
import com.gestiondepenses.service.RapportMensuelService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@RestController
@RequestMapping("/api/rapports/mensuels")
@Validated
public class RapportMensuelController {
    private final RapportMensuelService rapportService;

    public RapportMensuelController(RapportMensuelService rapportService) {
        this.rapportService = rapportService;
    }

    @PutMapping("/{annee}/{mois}")
    public RapportMensuelDto generer(@PathVariable @Min(2000) @Max(9999) Integer annee,
                                     @PathVariable @Min(1) @Max(12) Integer mois,
                                     @AuthenticationPrincipal ComptePrincipal principal) {
        return rapportService.generer(annee, mois, principal.getUtilisateurId());
    }
}
