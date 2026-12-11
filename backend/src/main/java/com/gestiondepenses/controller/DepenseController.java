package com.gestiondepenses.controller;
import com.gestiondepenses.dto.OperationDto;
import com.gestiondepenses.dto.OperationRequest;
import com.gestiondepenses.service.DepenseService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.gestiondepenses.security.ComptePrincipal;
import java.util.List;

@RestController
@RequestMapping("/api/depenses")
public class DepenseController {
    private final DepenseService depenseService;

    public DepenseController(DepenseService depenseService) {
        this.depenseService = depenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OperationDto creer(@Valid @RequestBody OperationRequest request,
                              @AuthenticationPrincipal ComptePrincipal principal) {
        return depenseService.creer(request, principal.getUtilisateurId());
    }

    @GetMapping
    public List<OperationDto> lister(@AuthenticationPrincipal ComptePrincipal principal) {
        return depenseService.lister(principal.getUtilisateurId());
    }

    @GetMapping("/{id}")
    public OperationDto obtenir(@PathVariable Integer id, @AuthenticationPrincipal ComptePrincipal principal) {
        return depenseService.obtenir(id, principal.getUtilisateurId());
    }

    @PutMapping("/{id}")
    public OperationDto modifier(@PathVariable Integer id, @Valid @RequestBody OperationRequest request,
                                 @AuthenticationPrincipal ComptePrincipal principal) {
        return depenseService.modifier(id, request, principal.getUtilisateurId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Integer id, @AuthenticationPrincipal ComptePrincipal principal) {
        depenseService.supprimer(id, principal.getUtilisateurId());
    }
}
