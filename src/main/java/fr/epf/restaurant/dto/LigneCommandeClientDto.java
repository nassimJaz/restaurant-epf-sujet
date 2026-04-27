package fr.epf.restaurant.dto;

public class LigneCommandeClientDto {
    private Long id;
    private Long commandeClientId;
    private PlatDto plat;
    private int quantite;

    public LigneCommandeClientDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCommandeClientId() {
        return commandeClientId;
    }

    public void setCommandeClientId(Long commandeClientId) {
        this.commandeClientId = commandeClientId;
    }

    public PlatDto getPlat() {
        return plat;
    }

    public void setPlat(PlatDto plat) {
        this.plat = plat;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }
}
