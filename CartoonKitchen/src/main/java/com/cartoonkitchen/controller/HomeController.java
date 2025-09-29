package com.cartoonkitchen.controller;

import com.cartoonkitchen.entity.Dish;
import com.cartoonkitchen.service.CategoryService;
import com.cartoonkitchen.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CategoryService categoryService;
    private final DishService dishService;

    @GetMapping("/")
    public String home(@RequestParam(name = "query", required = false) String query, Model model) {
        List<Dish> dishes = dishService.findAll();
        if (query != null && !query.isEmpty()) {
            String lowered = query.toLowerCase();
            dishes = dishes.stream()
                    .filter(d -> d.getName().toLowerCase().contains(lowered)
                            || d.getIngredients().stream().anyMatch(i -> i.getName().toLowerCase().contains(lowered)))
                    .collect(Collectors.toList());
            model.addAttribute("query", query);
        }
        model.addAttribute("dishes", dishes);
        model.addAttribute("categories", categoryService.findAll());
        return "home";
    }
}
