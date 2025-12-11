package com.example.demo.repository;

import com.example.demo.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // ✅ 查询某用户在某餐厅的收藏
    List<Favorite> findByUser_IdAndRestaurant_Id(Long userId, Long restaurantId);

    // ✅ 查询用户的所有收藏
    List<Favorite> findByUser_Id(Long userId);

    // ✅ 查询是否已收藏
    Optional<Favorite> findByUser_IdAndMenu_Id(Long userId, Long menuId);

    // ✅ 删除收藏
    void deleteByUser_IdAndMenu_Id(Long userId, Long menuId);
}
