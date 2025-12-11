package com.example.demo.controller;

import com.example.demo.model.Menu;
import com.example.demo.model.User;
import com.example.demo.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MenuController {

    @Autowired
    private MenuService menuService;

    // ❌ 禁止直接访问所有菜单，防止数据泄露
    @GetMapping("/menus")
    public ResponseEntity<?> getAllMenus() {
        return ResponseEntity.status(403).body("禁止访问所有菜单，请使用 /menus/restaurant/{id}");
    }

    // ✅ 根据餐厅ID获取该餐厅菜单
    @GetMapping("/menus/restaurant/{restaurantId}")
    public List<Menu> getMenusByRestaurant(@PathVariable Long restaurantId) {
        return menuService.findByRestaurantId(restaurantId);
    }

    // ✅ 餐厅添加新菜单（支持图片上传）
    @PostMapping(value = "/menus", consumes = {"multipart/form-data"})
    public ResponseEntity<Menu> createMenu(
            @RequestParam("name") String name,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "price", required = false) Double price,
            @RequestParam(value = "flavor", required = false) String flavor,
            @RequestParam(value = "ingredient", required = false) String ingredient,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "restaurantId") Long restaurantId,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        try {
            if (restaurantId == null) {
                return ResponseEntity.badRequest().build();
            }

            Menu menu = new Menu();
            menu.setName(name);
            menu.setCategory(category);
            menu.setPrice(price);
            menu.setFlavor(flavor);
            menu.setIngredient(ingredient);
            menu.setDescription(description);

            // ✅ 绑定所属餐厅
            User restaurant = new User();
            restaurant.setId(restaurantId);
            menu.setRestaurant(restaurant);

            Menu saved = menuService.saveMenu(menu, image);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ✅ 删除菜单（仅限本餐厅）
    @DeleteMapping("/menus/{id}/restaurant/{restaurantId}")
    public ResponseEntity<Void> deleteMenu(
            @PathVariable Long id,
            @PathVariable Long restaurantId
    ) {
        try {
            boolean deleted = menuService.deleteMenuByRestaurant(id, restaurantId);
            if (deleted) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(403).build(); // 不是该餐厅的菜单，禁止删除
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
