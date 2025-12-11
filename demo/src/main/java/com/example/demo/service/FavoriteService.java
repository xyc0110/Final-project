package com.example.demo.service;

import com.example.demo.model.Favorite;
import com.example.demo.repository.FavoriteRepository;
import com.example.demo.repository.MenuRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final MenuRepository menuRepository;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           UserRepository userRepository,
                           MenuRepository menuRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.menuRepository = menuRepository;
    }

    // 添加收藏（保持原样）
    public Favorite addFavorite(Long userId, Long menuId) {
        Optional<Favorite> existing = favoriteRepository.findByUser_IdAndMenu_Id(userId, menuId);
        if (existing.isPresent()) return existing.get();

        var user = userRepository.findById(userId).orElseThrow();
        var menu = menuRepository.findById(menuId).orElseThrow();
        var restaurant = menu.getRestaurant();

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setMenu(menu);
        favorite.setRestaurant(restaurant);

        return favoriteRepository.save(favorite);
    }

    // ✅ 修复删除收藏：必须加事务！
    @Transactional
    public void removeFavorite(Long userId, Long menuId) {
        favoriteRepository.findByUser_IdAndMenu_Id(userId, menuId)
                .ifPresent(favoriteRepository::delete);
    }

    public List<Favorite> getFavoritesByUserAndRestaurant(Long userId, Long restaurantId) {
        return favoriteRepository.findByUser_IdAndRestaurant_Id(userId, restaurantId);
    }

    public List<Favorite> getAllFavoritesByUser(Long userId) {
        return favoriteRepository.findByUser_Id(userId);
    }
}
