package fr.epf.restaurant.dto;

import java.util.List;

public class CommandeClientDto {
    private Long id;
    private ClientDto client;
    private String dateCommande;
    private String statut;
    private List<LigneCommandeClientDto> lignes;

    public CommandeClientDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ClientDto getClient() {
        return client;
    }

    public void setClient(ClientDto client) {
        this.client = client;
    }

    public String getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(String dateCommande) {
        this.dateCommande = dateCommande;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public List<LigneCommandeClientDto> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommandeClientDto> lignes) {
        this.lignes = lignes;
    }
}
