package com.cartoonkitchen.service.impl;

import com.cartoonkitchen.dto.DishRequestDTO;
import com.cartoonkitchen.entity.*;
import com.cartoonkitchen.repository.*;
import com.cartoonkitchen.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;
    private final StepRepository stepRepository;
    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;

    @Override
    public List<Dish> findAll() {
        return dishRepository.findAll();
    }

    @Override
    public void saveDish(Dish dish) {
        dishRepository.save(dish);
    }

    @Override
    public Optional<Dish> findById(Long id) {
        return dishRepository.findById(id);
    }

    @Override
    public void saveFullDish(DishRequestDTO dto) {
        Dish dish = new Dish();
        dish.setName(dto.getName());
        dish.setRecipe(String.join("\n", dto.getStepDescriptions()));

        Category category = categoryRepository.findByName(dto.getCategoryName())
                .orElseGet(() -> categoryRepository.save(new Category(dto.getCategoryName())));
        dish.setCategory(category);

        dish.setImageUrl(dto.getFinalImageUrl());
        dish.setCartoonImageUrl(dto.getCartoonImageUrl());

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        userRepository.findByUsername(username).ifPresent(dish::setAuthor);

        dish = dishRepository.save(dish);

        for (int i = 0; i < dto.getStepDescriptions().size(); i++) {
            Step step = new Step();
            step.setDish(dish);
            step.setDescription(dto.getStepDescriptions().get(i));
            stepRepository.save(step);
        }

        List<Ingredient> ingredients = new ArrayList<>();
        if (dto.getIngredientIds() != null) {
            ingredients.addAll(ingredientRepository.findAllById(dto.getIngredientIds()));
        }

        if (dto.getNewIngredients() != null) {
            for (String name : dto.getNewIngredients()) {
                Ingredient ingredient = ingredientRepository.findByName(name)
                        .orElseGet(() -> ingredientRepository.save(new Ingredient(name)));
                ingredients.add(ingredient);
            }
        }

        dish.setIngredients(ingredients);
        dishRepository.save(dish);
    }

    @Override
    public void deleteById(Long id) {
        dishRepository.deleteById(id);
    }
}
