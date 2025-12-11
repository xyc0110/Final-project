package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "menu")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;        // 菜名
    private String description; // 描述
    private double price;       // 价格

    // ✅ 关键修复：序列化时忽略 Lazy 代理和敏感字段
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id")
    @JsonIgnoreProperties({
            "hibernateLazyInitializer", "handler",
            "password", "email", "phone", "address", "birthday"
    })
    private User restaurant;    // 所属餐厅（User 外键）

    private String imageUrl;    // 图片 URL
    private String category;    // 分类
    private String flavor;      // 口味
    private String ingredient;  // 食材

    public Menu() {}

    public Menu(String name, String description, double price, User restaurant,
                String imageUrl, String category, String flavor, String ingredient) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.restaurant = restaurant;
        this.imageUrl = imageUrl;
        this.category = category;
        this.flavor = flavor;
        this.ingredient = ingredient;
    }

    // --- Getter / Setter ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public User getRestaurant() { return restaurant; }
    public void setRestaurant(User restaurant) { this.restaurant = restaurant; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getFlavor() { return flavor; }
    public void setFlavor(String flavor) { this.flavor = flavor; }

    public String getIngredient() { return ingredient; }
    public void setIngredient(String ingredient) { this.ingredient = ingredient; }
}
