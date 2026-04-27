package fr.epf.restaurant.dto;

import java.util.List;

public class PreparationResultDto {
    private CommandeClientDto commande;
    private List<AlerteStockDto> alertes;

    public PreparationResultDto() { }

    public CommandeClientDto getCommande() {
        return commande;
    }

    public void setCommande(CommandeClientDto commande) {
        this.commande = commande;
    }

    public List<AlerteStockDto> getAlertes() {
        return alertes;
    }

    public void setAlertes(List<AlerteStockDto> alertes) {
        this.alertes = alertes;
    }
}
