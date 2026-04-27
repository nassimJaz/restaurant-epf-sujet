package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dto.FournisseurDto;
import fr.epf.restaurant.dto.PrixIngredientDto;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.model.Fournisseur;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FournisseurService {
    private final FournisseurDao fournisseurDao;

    public FournisseurService(FournisseurDao fournisseurDao) {
        this.fournisseurDao = fournisseurDao;
    }

    public List<FournisseurDto> findAll() {
        return fournisseurDao.findAll().stream().map(this::toDto).toList();
    }

    public FournisseurDto save(FournisseurDto fournisseurDto) {
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setNom(fournisseurDto.getNom());
        fournisseur.setContact(fournisseurDto.getContact());
        fournisseur.setEmail(fournisseurDto.getEmail());
        Long id = fournisseurDao.save(fournisseur);
        return fournisseurDao.findById(id).map(this::toDto).orElse(null);
    }

    public List<PrixIngredientDto> getCatalogue(Long id) {
        fournisseurDao.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fournisseur introuvable : " + id));
        return fournisseurDao.findCatalogue(id);
    }

    private FournisseurDto toDto(Fournisseur fournisseur) {
        FournisseurDto dto = new FournisseurDto();
        dto.setId(fournisseur.getId());
        dto.setNom(fournisseur.getNom());
        dto.setContact(fournisseur.getContact());
        dto.setEmail(fournisseur.getEmail());
        return dto;
    }
}
