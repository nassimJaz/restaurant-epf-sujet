package fr.epf.restaurant.dto;

import java.util.List;

public class PlatDetailDto extends PlatDto {
    private List<PlatIngredientDto> ingredients;

    public PlatDetailDto() {}

    public List<PlatIngredientDto> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<PlatIngredientDto> ingredients) {
        this.ingredients = ingredients;
    }
}
