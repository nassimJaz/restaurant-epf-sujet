package fr.epf.restaurant.dto;

public class PlatIngredientDto {
    private IngredientDto ingredient;
    private double quantiteRequise;

    public PlatIngredientDto() {}

    public IngredientDto getIngredient() {
        return ingredient;
    }

    public void setIngredient(IngredientDto ingredient) {
        this.ingredient = ingredient;
    }

    public double getQuantiteRequise() {
        return quantiteRequise;
    }

    public void setQuantiteRequise(double quantiteRequise) {
        this.quantiteRequise = quantiteRequise;
    }
}
