package com.example.demo.repository;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // ✅ 按旧 username 查询（兼容旧数据）
    List<Order> findByUsername(String username);

    // ✅ 按顾客外键查询
    List<Order> findByUser_Id(Long userId);

    // ✅ 按餐厅外键查询
    List<Order> findByRestaurant_Id(Long restaurantId);

    // ✅ 获取所有订单项（协同过滤算法用）
    @Query("SELECT oi FROM OrderItem oi")
    List<OrderItem> findAllOrderItems();
}
