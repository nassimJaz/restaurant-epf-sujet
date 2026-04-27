package fr.epf.restaurant.dto;

import java.util.List;

public class CommandeFournisseurDto {
    private Long id;
    private FournisseurDto fournisseur;
    private String dateCommande;
    private String statut;
    private List<LigneCommandeFournisseurDto> lignes;

    public CommandeFournisseurDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FournisseurDto getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(FournisseurDto fournisseur) {
        this.fournisseur = fournisseur;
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

    public List<LigneCommandeFournisseurDto> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommandeFournisseurDto> lignes) {
        this.lignes = lignes;
    }
}
