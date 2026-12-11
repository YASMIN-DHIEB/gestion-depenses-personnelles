package com.gestiondepenses.controller;
import com.gestiondepenses.dto.UtilisateurDto;
import com.gestiondepenses.security.ComptePrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {
    @GetMapping
    public UtilisateurDto obtenir(@AuthenticationPrincipal ComptePrincipal principal) {
        return new UtilisateurDto(principal.getUtilisateurId());
    }
}
