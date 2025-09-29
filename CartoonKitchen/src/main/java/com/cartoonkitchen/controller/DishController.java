package com.cartoonkitchen.controller;

import com.cartoonkitchen.entity.Dish;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import com.cartoonkitchen.dto.DishRequestDTO;
import com.cartoonkitchen.service.DishService;
import com.cartoonkitchen.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dishes")
public class DishController {

    private final DishService dishService;
    private final IngredientRepository ingredientRepository;

    @PostMapping("/add")
    public String addDish(@ModelAttribute @Valid DishRequestDTO dishDto,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("ingredients", ingredientRepository.findAll());
            return "add-dish";
        }

        try {
            dishService.saveFullDish(dishDto);
            redirectAttributes.addFlashAttribute("message", "Блюдо добавлено!");
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении блюда: " + e.getMessage());
            return "redirect:/dishes/add";
        }
    }

    @GetMapping("/add")
    public String showAddDishForm(Model model) {
        model.addAttribute("ingredients", ingredientRepository.findAll());
        return "add-dish";
    }

    @GetMapping("/{id}")
    public String viewDish(@PathVariable Long id, Model model) {
        Dish dish = dishService.findById(id).orElseThrow(() -> new RuntimeException("Блюдо не найдено"));
        model.addAttribute("dish", dish);
        return "dish-view";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteDish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        dishService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Блюдо удалено");
        return "redirect:/";
    }
}
