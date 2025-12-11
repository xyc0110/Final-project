package com.example.demo.repository;

import com.example.demo.model.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    // ✅ 按餐厅ID查询（一个餐厅的所有菜品）
    List<Menu> findByRestaurant_Id(Long restaurantId);

    // ✅ 按分类查询
    List<Menu> findByCategory(String category);

    // ✅ 推荐系统方法（新增）
    // 1️⃣ 同餐厅内，排除当前菜品，取前三
    List<Menu> findTop3ByRestaurant_IdAndIdNot(Long restaurantId, Long excludeId);

    // 2️⃣ 某餐厅热门菜（前五个）
    List<Menu> findTop5ByRestaurant_Id(Long restaurantId);
}
