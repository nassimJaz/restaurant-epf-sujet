package fr.epf.restaurant;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.AlerteStockDto;
import fr.epf.restaurant.dto.CommandeClientDto;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.exception.StatutInvalideException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.service.CommandeClientService;
import fr.epf.restaurant.service.StockService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class CommandeClientServiceTest {

    @Autowired
    private CommandeClientService commandeClientService;

    @Autowired
    private IngredientDao ingredientDao;

    @Autowired
    private StockService stockService;

    @Test
    void creerCommande_clientExistant_retourneCommande() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(1L);
        req.setLignes(List.of(ligne(1L, 1)));

        CommandeClientDto commande = commandeClientService.creer(req);

        assertNotNull(commande.getId());
        assertEquals("EN_ATTENTE", commande.getStatut());
        assertEquals(1, commande.getLignes().size());
    }

    @Test
    void preparerCommande_stockSuffisant_decrementeStock() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(1L);
        req.setLignes(List.of(ligne(2L, 1))); // 1 Omelette aux lardons (3 oeufs)

        CommandeClientDto commande = commandeClientService.creer(req);
        double stockAvant = ingredientDao.findById(2L).get().getStockActuel();

        commandeClientService.passerEnPreparation(commande.getId());

        double stockApres = ingredientDao.findById(2L).get().getStockActuel();
        assertEquals(stockAvant - 3.0, stockApres, 0.001);
    }

    @Test
    void servir_commandeEnPreparation_statutSERVIE() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(2L);
        req.setLignes(List.of(ligne(2L, 1)));
        CommandeClientDto commande = commandeClientService.creer(req);
        commandeClientService.passerEnPreparation(commande.getId());

        CommandeClientDto servie = commandeClientService.servir(commande.getId());

        assertEquals("SERVIE", servie.getStatut());
    }

    @Test
    void annuler_commandeEnAttente_statutANNULEE() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(1L);
        req.setLignes(List.of(ligne(1L, 1)));
        CommandeClientDto commande = commandeClientService.creer(req);

        CommandeClientDto annulee = commandeClientService.annuler(commande.getId());

        assertEquals("ANNULEE", annulee.getStatut());
    }

    @Test
    void findAll_filtreParStatut_retourneSeulementCeStatut() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(1L);
        req.setLignes(List.of(ligne(2L, 1)));
        CommandeClientDto commande = commandeClientService.creer(req);
        commandeClientService.passerEnPreparation(commande.getId());

        List<CommandeClientDto> enPreparation = commandeClientService.findAll("EN_PREPARATION");

        assertTrue(enPreparation.stream().allMatch(c -> "EN_PREPARATION".equals(c.getStatut())));
    }

    @Test
    void supprimerCommande_existante_disparaitDeLaListe() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(3L);
        req.setLignes(List.of(ligne(1L, 1)));
        CommandeClientDto commande = commandeClientService.creer(req);

        commandeClientService.supprimer(commande.getId());

        assertThrows(ResourceNotFoundException.class,
            () -> commandeClientService.findById(commande.getId()));
    }

    @Test
    void alertesStock_ingredientSousSeuil_estRetourne() {
        // Vider presque tout le stock d'oeufs (id=2, seuil=6, stock_initial=24)
        ingredientDao.decrementerStock(2L, 22.0); // 24 - 22 = 2

        List<AlerteStockDto> alertes = stockService.getAlertes();

        // Utilisation de getIngredient().getId() suite au changement de DTO
        assertTrue(alertes.stream().anyMatch(a -> a.getIngredient().getId().equals(2L)));
    }

    @Test
    void creerCommande_clientInexistant_leveResourceNotFoundException() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(9999L);
        req.setLignes(List.of(ligne(1L, 1)));

        assertThrows(ResourceNotFoundException.class,
            () -> commandeClientService.creer(req));
    }

    @Test
    void preparerCommande_stockInsuffisant_leveStockInsuffisantException() {
        ingredientDao.decrementerStock(2L, 24.0); // Vider les oeufs

        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(1L);
        req.setLignes(List.of(ligne(1L, 1))); // Quiche Lorraine (3 oeufs)
        CommandeClientDto commande = commandeClientService.creer(req);

        assertThrows(StockInsuffisantException.class,
            () -> commandeClientService.passerEnPreparation(commande.getId()));
    }

    @Test
    void annuler_commandeServie_leveStatutInvalideException() {
        CreerCommandeClientRequest req = new CreerCommandeClientRequest();
        req.setClientId(1L);
        req.setLignes(List.of(ligne(2L, 1)));
        CommandeClientDto commande = commandeClientService.creer(req);
        commandeClientService.passerEnPreparation(commande.getId());
        commandeClientService.servir(commande.getId());

        assertThrows(StatutInvalideException.class,
            () -> commandeClientService.annuler(commande.getId()));
    }

    private CreerCommandeClientRequest.LigneRequest ligne(Long platId, int qte) {
        CreerCommandeClientRequest.LigneRequest l = new CreerCommandeClientRequest.LigneRequest();
        l.setPlatId(platId);
        l.setQuantite(qte);
        return l;
    }
}
