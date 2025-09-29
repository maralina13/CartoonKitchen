package com.cartoonkitchen.repository;

import com.cartoonkitchen.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DishRepository extends JpaRepository<Dish, Long> {
    @Query("SELECT d FROM Dish d WHERE d.category.name = :categoryName")
    List<Dish> findAllByCategoryName(@Param("categoryName") String categoryName);

    @Query("SELECT d FROM Dish d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :part, '%'))")
    List<Dish> searchByNameLike(@Param("part") String part);
}
