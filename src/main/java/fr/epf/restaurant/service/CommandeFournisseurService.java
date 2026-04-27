package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CommandeFournisseurDto;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.dto.FournisseurDto;
import fr.epf.restaurant.dto.IngredientDto;
import fr.epf.restaurant.dto.LigneCommandeFournisseurDto;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.exception.StatutInvalideException;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.LigneCommandeFournisseur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommandeFournisseurService {
    private final CommandeFournisseurDao commandeDao;
    private final FournisseurDao fournisseurDao;
    private final IngredientDao ingredientDao;

    public CommandeFournisseurService(CommandeFournisseurDao commandeDao, FournisseurDao fournisseurDao,
                                      IngredientDao ingredientDao) {
        this.commandeDao = commandeDao;
        this.fournisseurDao = fournisseurDao;
        this.ingredientDao = ingredientDao;
    }

    public List<CommandeFournisseurDto> findAll(String statut) {
        return commandeDao.findAll(statut).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CommandeFournisseurDto findById(Long id) {
        return commandeDao.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Commande fournisseur introuvable : " + id));
    }

    @Transactional
    public CommandeFournisseurDto creer(CreerCommandeFournisseurRequest req) {
        fournisseurDao.findById(req.getFournisseurId())
                .orElseThrow(() -> new ResourceNotFoundException("Fournisseur introuvable"));

        Long commandeId = commandeDao.save(req.getFournisseurId());

        for (CreerCommandeFournisseurRequest.LigneRequest ligne : req.getLignes()) {
            ingredientDao.findById(ligne.getIngredientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ingrédient introuvable"));
            commandeDao.addLigne(commandeId, ligne.getIngredientId(),
                                 ligne.getQuantite(), ligne.getPrixUnitaire());
        }

        return findById(commandeId);
    }

    @Transactional
    public CommandeFournisseurDto envoyer(Long id) {
        CommandeFournisseurDto commande = findById(id);
        if (!"EN_ATTENTE".equals(commande.getStatut())) {
            throw new StatutInvalideException("La commande doit être EN_ATTENTE pour être envoyée");
        }
        commandeDao.updateStatut(id, "ENVOYEE");
        return findById(id);
    }

    @Transactional
    public CommandeFournisseurDto recevoir(Long id) {
        CommandeFournisseur commande = commandeDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande fournisseur introuvable : " + id));
        if (!"ENVOYEE".equals(commande.getStatut())) {
            throw new StatutInvalideException("La commande doit être ENVOYEE pour être reçue");
        }

        for (LigneCommandeFournisseur ligne : commande.getLignes()) {
            ingredientDao.incrementerStock(
                ligne.getIngredient().getId(),
                ligne.getQuantiteCommandee()
            );
        }

        commandeDao.updateStatut(id, "RECUE");
        return findById(id);
    }

    @Transactional
    public CommandeFournisseurDto annuler(Long id) {
        CommandeFournisseurDto commande = findById(id);
        if ("RECUE".equals(commande.getStatut())) {
            throw new StatutInvalideException("Impossible d'annuler une commande déjà reçue");
        }
        commandeDao.updateStatut(id, "ANNULEE");
        return findById(id);
    }

    @Transactional
    public void supprimer(Long id) {
        findById(id);
        commandeDao.delete(id);
    }

    private CommandeFournisseurDto toDto(CommandeFournisseur model) {
        CommandeFournisseurDto dto = new CommandeFournisseurDto();
        dto.setId(model.getId());
        dto.setStatut(model.getStatut());
        dto.setDateCommande(model.getDateCommande().toString());

        if (model.getFournisseur() != null) {
            FournisseurDto fournisseurDto = new FournisseurDto();
            fournisseurDto.setId(model.getFournisseur().getId());
            fournisseurDto.setNom(model.getFournisseur().getNom());
            fournisseurDto.setContact(model.getFournisseur().getContact());
            fournisseurDto.setEmail(model.getFournisseur().getEmail());
            dto.setFournisseur(fournisseurDto);
        }

        if (model.getLignes() != null) {
            dto.setLignes(model.getLignes().stream().map(this::ligneToDto).collect(Collectors.toList()));
        }
        return dto;
    }

    private LigneCommandeFournisseurDto ligneToDto(LigneCommandeFournisseur model) {
        LigneCommandeFournisseurDto dto = new LigneCommandeFournisseurDto();
        dto.setId(model.getId());
        dto.setCommandeFournisseurId(model.getCommandeFournisseurId());
        dto.setQuantiteCommandee(model.getQuantiteCommandee());
        dto.setPrixUnitaire(model.getPrixUnitaire());

        if (model.getIngredient() != null) {
            IngredientDto ingredientDto = new IngredientDto();
            ingredientDto.setId(model.getIngredient().getId());
            ingredientDto.setNom(model.getIngredient().getNom());
            ingredientDto.setUnite(model.getIngredient().getUnite());
            ingredientDto.setStockActuel(model.getIngredient().getStockActuel());
            ingredientDto.setSeuilAlerte(model.getIngredient().getSeuilAlerte());
            dto.setIngredient(ingredientDto);
        }
        return dto;
    }
}
