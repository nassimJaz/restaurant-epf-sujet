package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.AlerteStockDto;
import fr.epf.restaurant.dto.IngredientDto;
import fr.epf.restaurant.dto.RecommandationDto;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.model.Ingredient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {
    private final IngredientDao ingredientDao;

    public StockService(IngredientDao ingredientDao) {
        this.ingredientDao = ingredientDao;
    }

    public List<IngredientDto> findAll() {
        return ingredientDao.findAll().stream().map(this::toDto).toList();
    }

    public List<IngredientDto> findIngredientsSousAlerte() {
        return ingredientDao.findSousAlerte().stream().map(this::toDto).toList();
    }

    public List<AlerteStockDto> getAlertes() {
        return ingredientDao.findSousAlerte().stream()
            .map(ing -> {
                AlerteStockDto dto = new AlerteStockDto();
                dto.setIngredient(toDto(ing));
                dto.setStockActuel(ing.getStockActuel());
                dto.setSeuilAlerte(ing.getSeuilAlerte());
                dto.setQuantiteCommandee(2 * (ing.getSeuilAlerte() - ing.getStockActuel()));
                dto.setCommandeFournisseurId(null);
                return dto;
            })
            .toList();
    }

    public RecommandationDto getRecommandation(Long ingredientId) {
        Ingredient ing = ingredientDao.findById(ingredientId)
            .orElseThrow(() -> new ResourceNotFoundException("Ingrédient introuvable"));

        // Le DAO renvoie directement un RecommandationDto, plus de risque de 500 avec des Map/Cast
        RecommandationDto recom = ingredientDao.findFournisseurLeMoinsCher(ingredientId)
            .orElseThrow(() -> new ResourceNotFoundException("Aucun fournisseur pour cet ingrédient"));

        // Calcul de la quantité recommandée
        double stock = ing.getStockActuel();
        double seuil = ing.getSeuilAlerte();
        double qte = (seuil > stock) ? 2 * (seuil - stock) : seuil;
        recom.setQuantiteRecommandee(qte);

        return recom;
    }

    public List<RecommandationDto> getPrix(Long id) {
        ingredientDao.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ingrédient introuvable : " + id));
        return ingredientDao.findPrixParFournisseur(id);
    }

    private IngredientDto toDto(Ingredient ingredient) {
        IngredientDto dto = new IngredientDto();
        dto.setId(ingredient.getId());
        dto.setNom(ingredient.getNom());
        dto.setUnite(ingredient.getUnite());
        dto.setStockActuel(ingredient.getStockActuel());
        dto.setSeuilAlerte(ingredient.getSeuilAlerte());
        return dto;
    }
}
