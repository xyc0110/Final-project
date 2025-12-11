package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "revenue")
public class Revenue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 餐厅 ID（外键），先用普通字段，不建立实体关联，保持你的风格一致
    private Long restaurantId;

    // 日期（每天一条）
    private LocalDate date;

    // 当日营业额
    private Double amount;

    public Revenue() {}

    public Revenue(Long restaurantId, LocalDate date, Double amount) {
        this.restaurantId = restaurantId;
        this.date = date;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}
