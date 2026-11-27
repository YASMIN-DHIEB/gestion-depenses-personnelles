package com.gestiondepenses.controller;
import com.gestiondepenses.dto.CategorieDto;
import com.gestiondepenses.service.CategorieService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;
@RestController
@RequestMapping("/api/categories")
public class CategorieController {
    private final CategorieService service;
    public CategorieController(CategorieService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public CategorieDto creer(@Valid @RequestBody CategorieDto request) { return service.creer(request); }
    @GetMapping public List<CategorieDto> lister() { return service.lister(); }
    @GetMapping("/{id}") public CategorieDto obtenir(@PathVariable Integer id) { return service.obtenir(id); }
}
