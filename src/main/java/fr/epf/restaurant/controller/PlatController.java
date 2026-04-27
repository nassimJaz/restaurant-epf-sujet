package fr.epf.restaurant.controller;

import fr.epf.restaurant.dto.PlatDetailDto;
import fr.epf.restaurant.dto.PlatDto;
import fr.epf.restaurant.service.PlatService;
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
@RequestMapping("/api/plats")
public class PlatController {
    private final PlatService service;

    public PlatController(PlatService service) {
        this.service = service;
    }

    @GetMapping
    public List<PlatDto> lister() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PlatDetailDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlatDto creer(@RequestBody PlatDto platDto) {
        return service.save(platDto);
    }
}
