package com.example.demo.service;

import com.example.demo.model.Menu;
import com.example.demo.repository.MenuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MenuService {

    @Autowired
    private MenuRepository menuRepository;

    // ✅ 图片上传目录
    private static final String UPLOAD_DIR = "E:/demo/uploads/";

    // ✅ 按餐厅获取菜单
    public List<Menu> findByRestaurantId(Long restaurantId) {
        return menuRepository.findByRestaurant_Id(restaurantId);
    }

    // ✅ 保存菜单 + 上传图片
    public Menu saveMenu(Menu menu, MultipartFile image) {
        try {
            if (image != null && !image.isEmpty()) {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                    System.out.println("📁 创建上传目录：" + uploadPath.toAbsolutePath());
                }

                String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                image.transferTo(filePath.toFile());
                menu.setImageUrl("/uploads/" + fileName);
            }

            return menuRepository.save(menu);

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("图片上传失败：" + e.getMessage(), e);
        }
    }

    // ✅ 删除菜单（仅限本餐厅）
    public boolean deleteMenuByRestaurant(Long menuId, Long restaurantId) {
        Optional<Menu> menuOpt = menuRepository.findById(menuId);
        if (menuOpt.isPresent()) {
            Menu menu = menuOpt.get();
            if (menu.getRestaurant() != null && menu.getRestaurant().getId().equals(restaurantId)) {
                menuRepository.deleteById(menuId);
                System.out.println("✅ 删除成功：菜单ID " + menuId + " 属于餐厅ID " + restaurantId);
                return true;
            } else {
                System.out.println("⚠️ 拒绝删除：菜单不属于该餐厅");
                return false;
            }
        } else {
            System.out.println("❌ 未找到菜单 ID: " + menuId);
            return false;
        }
    }
}
