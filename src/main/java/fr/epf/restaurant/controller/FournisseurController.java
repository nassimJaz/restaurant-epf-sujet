package fr.epf.restaurant.controller;

import fr.epf.restaurant.dto.FournisseurDto;
import fr.epf.restaurant.dto.PrixIngredientDto;
import fr.epf.restaurant.service.FournisseurService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fournisseurs")
public class FournisseurController {
    private final FournisseurService service;

    public FournisseurController(FournisseurService service) {
        this.service = service;
    }

    @GetMapping
    public List<FournisseurDto> lister() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FournisseurDto creer(@RequestBody FournisseurDto fournisseurDto) {
        return service.save(fournisseurDto);
    }

    @GetMapping("/{id}/catalogue")
    public List<PrixIngredientDto> getCatalogue(@PathVariable Long id) {
        return service.getCatalogue(id);
    }
}
