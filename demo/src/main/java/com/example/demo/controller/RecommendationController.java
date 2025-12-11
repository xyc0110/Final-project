package com.example.demo.controller;

import com.example.demo.model.Menu;
import com.example.demo.service.RecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@CrossOrigin(origins = "*")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    // 🍟 Item-based 推荐（同餐厅）
    @GetMapping("/item/{menuId}")
    public List<Menu> recommendItemBased(@PathVariable Long menuId) {
        return recommendationService.recommendItemBased(menuId);
    }

    // 🧠 User-based 推荐（跨餐厅）
    @GetMapping("/user/{userId}/restaurant/{restaurantId}")
    public List<Menu> recommendUserBased(
            @PathVariable Long userId,
            @PathVariable Long restaurantId
    ) {
        return recommendationService.recommendUserBased(userId, restaurantId);
    }
   }