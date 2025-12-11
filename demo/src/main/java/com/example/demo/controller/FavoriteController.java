package com.example.demo.controller;

import com.example.demo.model.Favorite;
import com.example.demo.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // ✅ 添加收藏
    @PostMapping("/{userId}/{menuId}")
    public Favorite addFavorite(@PathVariable Long userId, @PathVariable Long menuId) {
        return favoriteService.addFavorite(userId, menuId);
    }

    // ✅ 删除收藏（必须加 @ResponseStatus）
    @DeleteMapping("/{userId}/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)   // ←←← 非常重要！！
    public void removeFavorite(@PathVariable Long userId, @PathVariable Long menuId) {
        favoriteService.removeFavorite(userId, menuId);
    }

    // ✅ 获取用户在某餐厅的收藏
    @GetMapping("/{userId}/restaurant/{restaurantId}")
    public List<Favorite> getFavoritesByRestaurant(@PathVariable Long userId, @PathVariable Long restaurantId) {
        return favoriteService.getFavoritesByUserAndRestaurant(userId, restaurantId);
    }

    // ✅ 获取用户的所有收藏
    @GetMapping("/{userId}")
    public List<Favorite> getAllFavorites(@PathVariable Long userId) {
        return favoriteService.getAllFavoritesByUser(userId);
    }
}
