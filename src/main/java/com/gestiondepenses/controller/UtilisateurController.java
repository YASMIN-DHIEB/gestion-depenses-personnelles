package com.gestiondepenses.controller;
import com.gestiondepenses.dto.UtilisateurDto;
import com.gestiondepenses.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {
    private final UtilisateurService service;
    public UtilisateurController(UtilisateurService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public UtilisateurDto creer() { return service.creer(); }
    @GetMapping public List<UtilisateurDto> lister() { return service.lister(); }
    @GetMapping("/{id}") public UtilisateurDto obtenir(@PathVariable Integer id) { return service.obtenir(id); }
}
