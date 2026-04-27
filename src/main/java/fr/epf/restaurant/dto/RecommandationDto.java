package fr.epf.restaurant.dto;

public class RecommandationDto {
    private Long fournisseurId;
    private String fournisseurNom;
    private double prixUnitaire;
    private double quantiteRecommandee;

    public RecommandationDto() { }

    public Long getFournisseurId() {
        return fournisseurId;
    }

    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public String getFournisseurNom() {
        return fournisseurNom;
    }

    public void setFournisseurNom(String fournisseurNom) {
        this.fournisseurNom = fournisseurNom;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public double getQuantiteRecommandee() {
        return quantiteRecommandee;
    }

    public void setQuantiteRecommandee(double quantiteRecommandee) {
        this.quantiteRecommandee = quantiteRecommandee;
    }
}
