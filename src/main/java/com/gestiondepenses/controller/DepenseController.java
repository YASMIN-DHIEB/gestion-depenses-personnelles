package com.gestiondepenses.controller;
import com.gestiondepenses.dto.OperationDto;
import com.gestiondepenses.dto.OperationRequest;
import com.gestiondepenses.service.DepenseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;
@RestController
@RequestMapping("/api/depenses")
public class DepenseController {
    private final DepenseService service;
    public DepenseController(DepenseService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public OperationDto creer(@Valid @RequestBody OperationRequest request) { return service.creer(request); }
    @GetMapping public List<OperationDto> lister() { return service.lister(); }
    @GetMapping("/{id}") public OperationDto obtenir(@PathVariable Integer id) { return service.obtenir(id); }
}
