package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.ClientDao;
import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.ClientDto;
import fr.epf.restaurant.dto.CommandeClientDto;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.LigneCommandeClientDto;
import fr.epf.restaurant.dto.PlatDto;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.exception.StatutInvalideException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.LigneCommandeClient;
import fr.epf.restaurant.model.Plat;
import fr.epf.restaurant.model.PlatIngredient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommandeClientService {
    private final CommandeClientDao commandeDao;
    private final ClientDao clientDao;
    private final PlatDao platDao;
    private final IngredientDao ingredientDao;
    private final StockService stockService;

    public CommandeClientService(CommandeClientDao commandeDao, ClientDao clientDao, PlatDao platDao,
                                 IngredientDao ingredientDao, StockService stockService) {
        this.commandeDao = commandeDao;
        this.clientDao = clientDao;
        this.platDao = platDao;
        this.ingredientDao = ingredientDao;
        this.stockService = stockService;
    }

    public List<CommandeClientDto> findAll(String statut) {
        return commandeDao.findAll(statut).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CommandeClientDto findById(Long id) {
        return commandeDao.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }

    @Transactional
    public CommandeClientDto creer(CreerCommandeClientRequest req) {
        clientDao.findById(req.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + req.getClientId()));

        Long commandeId = commandeDao.save(req.getClientId());

        for (CreerCommandeClientRequest.LigneRequest ligne : req.getLignes()) {
            platDao.findById(ligne.getPlatId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plat introuvable : " + ligne.getPlatId()));
            commandeDao.addLigne(commandeId, ligne.getPlatId(), ligne.getQuantite());
        }

        return findById(commandeId);
    }

    @Transactional
    public PreparationResultDto passerEnPreparation(Long id) {
        CommandeClient commande = commandeDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable"));

        if (!"EN_ATTENTE".equals(commande.getStatut())) {
            throw new StatutInvalideException("La commande doit être EN_ATTENTE pour être préparée");
        }

        for (LigneCommandeClient ligne : commande.getLignes()) {
            Plat platComplet = platDao.findWithIngredients(ligne.getPlat().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plat introuvable"));

            for (PlatIngredient pi : platComplet.getIngredients()) {
                double requis = pi.getQuantiteRequise() * ligne.getQuantite();
                if (pi.getIngredient().getStockActuel() < requis) {
                    throw new StockInsuffisantException(
                            "Stock insuffisant pour " + pi.getIngredient().getNom() +
                                    " (requis: " + requis + ", disponible: " + pi.getIngredient().getStockActuel() + ")"
                    );
                }
            }

            for (PlatIngredient pi : platComplet.getIngredients()) {
                double consomme = pi.getQuantiteRequise() * ligne.getQuantite();
                ingredientDao.decrementerStock(pi.getIngredient().getId(), consomme);
            }
        }

        commandeDao.updateStatut(id, "EN_PREPARATION");

        PreparationResultDto result = new PreparationResultDto();
        result.setCommande(findById(id));
        result.setAlertes(stockService.getAlertes());
        return result;
    }

    @Transactional
    public CommandeClientDto servir(Long id) {
        CommandeClientDto commande = findById(id);
        if (!"EN_PREPARATION".equals(commande.getStatut())) {
            throw new StatutInvalideException("La commande doit être EN_PREPARATION pour être servie");
        }
        commandeDao.updateStatut(id, "SERVIE");
        return findById(id);
    }

    @Transactional
    public CommandeClientDto annuler(Long id) {
        CommandeClientDto commande = findById(id);
        if ("SERVIE".equals(commande.getStatut())) {
            throw new StatutInvalideException("Impossible d'annuler une commande déjà servie");
        }
        commandeDao.updateStatut(id, "ANNULEE");
        return findById(id);
    }

    @Transactional
    public void supprimer(Long id) {
        findById(id);
        commandeDao.delete(id);
    }

    private CommandeClientDto toDto(CommandeClient model) {
        CommandeClientDto dto = new CommandeClientDto();
        dto.setId(model.getId());
        dto.setStatut(model.getStatut());
        dto.setDateCommande(model.getDateCommande().toString());

        if (model.getClient() != null) {
            ClientDto clientDto = new ClientDto();
            clientDto.setId(model.getClient().getId());
            clientDto.setNom(model.getClient().getNom());
            clientDto.setPrenom(model.getClient().getPrenom());
            clientDto.setEmail(model.getClient().getEmail());
            clientDto.setTelephone(model.getClient().getTelephone());
            dto.setClient(clientDto);
        }

        if (model.getLignes() != null) {
            dto.setLignes(model.getLignes().stream().map(this::ligneToDto).collect(Collectors.toList()));
        }
        return dto;
    }

    private LigneCommandeClientDto ligneToDto(LigneCommandeClient model) {
        LigneCommandeClientDto dto = new LigneCommandeClientDto();
        dto.setId(model.getId());
        dto.setCommandeClientId(model.getCommandeClientId());
        dto.setQuantite(model.getQuantite());

        if (model.getPlat() != null) {
            PlatDto platDto = new PlatDto();
            platDto.setId(model.getPlat().getId());
            platDto.setNom(model.getPlat().getNom());
            platDto.setDescription(model.getPlat().getDescription());
            platDto.setPrix(model.getPlat().getPrix());
            dto.setPlat(platDto);
        }
        return dto;
    }
}
