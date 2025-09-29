package com.cartoonkitchen.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DishRequestDTO {
    private String name;
    private String categoryName;
    private List<Long> ingredientIds;
    private List<String> newIngredients;

    private String finalImageUrl;
    private String cartoonImageUrl;

    private List<String> stepDescriptions;
}
