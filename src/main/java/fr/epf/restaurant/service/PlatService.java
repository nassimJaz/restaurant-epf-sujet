package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.IngredientDto;
import fr.epf.restaurant.dto.PlatDetailDto;
import fr.epf.restaurant.dto.PlatDto;
import fr.epf.restaurant.dto.PlatIngredientDto;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.Plat;
import fr.epf.restaurant.model.PlatIngredient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlatService {
    private final PlatDao platDao;

    public PlatService(PlatDao platDao) {
        this.platDao = platDao;
    }

    public List<PlatDto> findAll() {
        return platDao.findAll().stream().map(this::toDto).toList();
    }

    public PlatDetailDto findById(Long id) {
        return platDao.findWithIngredients(id)
            .map(this::toDetailDto)
            .orElseThrow(() -> new ResourceNotFoundException("Plat introuvable : " + id));
    }

    public PlatDto save(PlatDto platDto) {
        Plat plat = new Plat();
        plat.setNom(platDto.getNom());
        plat.setDescription(platDto.getDescription());
        plat.setPrix(platDto.getPrix());
        Long id = platDao.save(plat);
        return platDao.findById(id).map(this::toDto).orElse(null);
    }

    private PlatDto toDto(Plat plat) {
        PlatDto dto = new PlatDto();
        dto.setId(plat.getId());
        dto.setNom(plat.getNom());
        dto.setDescription(plat.getDescription());
        dto.setPrix(plat.getPrix());
        return dto;
    }

    private PlatDetailDto toDetailDto(Plat plat) {
        PlatDetailDto dto = new PlatDetailDto();
        dto.setId(plat.getId());
        dto.setNom(plat.getNom());
        dto.setDescription(plat.getDescription());
        dto.setPrix(plat.getPrix());
        if (plat.getIngredients() != null) {
            dto.setIngredients(plat.getIngredients().stream().map(this::toIngredientDto).toList());
        }
        return dto;
    }

    private PlatIngredientDto toIngredientDto(PlatIngredient pi) {
        PlatIngredientDto dto = new PlatIngredientDto();
        dto.setQuantiteRequise(pi.getQuantiteRequise());
        if (pi.getIngredient() != null) {
            Ingredient ing = pi.getIngredient();
            IngredientDto ingDto = new IngredientDto();
            ingDto.setId(ing.getId());
            ingDto.setNom(ing.getNom());
            ingDto.setUnite(ing.getUnite());
            ingDto.setStockActuel(ing.getStockActuel());
            ingDto.setSeuilAlerte(ing.getSeuilAlerte());
            dto.setIngredient(ingDto);
        }
        return dto;
    }
}
