package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.Revenue;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.RevenueRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RevenueRepository revenueRepository;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        RevenueRepository revenueRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.revenueRepository = revenueRepository;
    }

    // ✅ 保存订单（顾客下单）
    public Order saveOrder(Order order) {
        order.setOrderTime(LocalDateTime.now());
        order.setCompleted(false);

        // ✅ 绑定顾客外键（兼容旧字段 username）
        if (order.getUsername() != null && order.getUser() == null) {
            userRepository.findByUsername(order.getUsername())
                    .ifPresent(order::setUser);
        }

        // ✅ 绑定餐厅外键（restaurantId 前端传入）
        if (order.getRestaurantId() != null) {
            userRepository.findById(order.getRestaurantId())
                    .ifPresent(order::setRestaurant);
        }

        // ✅ 绑定订单项外键
        if (order.getItems() != null) {
            order.getItems().forEach(item -> item.setOrder(order));
        }

        // ⭐ 保存订单到数据库
        Order savedOrder = orderRepository.save(order);

        // ⭐⭐⭐ 每日营业额写入/累加（自动记账）
        if (savedOrder.getRestaurant() != null) {

            Long restaurantId = savedOrder.getRestaurant().getId();
            double amount = savedOrder.getTotalPrice();
            LocalDate today = LocalDate.now();

            // 查今日是否已有营业额记录
            Revenue revenue = revenueRepository
                    .findByRestaurantIdAndDate(restaurantId, today)
                    .orElse(new Revenue(restaurantId, today, 0.0));

            // 累加今日营业额
            revenue.setAmount(revenue.getAmount() + amount);

            revenueRepository.save(revenue);
        }

        return savedOrder;
    }

    // ✅ 顾客订单查询（根据 username 或 user_id）
    public List<Order> getOrdersByUsername(String username) {
        return orderRepository.findByUsername(username);
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUser_Id(userId);
    }

    // ✅ 餐厅订单查询
    public List<Order> getOrdersByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurant_Id(restaurantId);
    }

    // ✅ 餐厅完成订单
    public boolean completeOrderForRestaurant(Long orderId, Long restaurantId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getRestaurant() != null &&
                    order.getRestaurant().getId().equals(restaurantId)) {
                order.setCompleted(true);
                orderRepository.save(order);
                return true;
            }
        }
        return false;
    }

    // ✅ 获取所有订单项（用于协同过滤统计）
    public List<com.example.demo.model.OrderItem> getAllOrderItems() {
        return orderRepository.findAllOrderItems();
    }
}
